package com.smartcampus.feature.buspass.service;

import com.smartcampus.common.*;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.buspass.dto.BusPassDto.*;
import com.smartcampus.feature.document.PdfRenderer;
import com.smartcampus.feature.document.PdfRenderer.CardData;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BusPassService {
    private static final SecureRandom RNG = new SecureRandom();
    private final CurrentUser current;
    private final AccessGuard guard;
    private final BusPassRepository passes;
    private final StudentRepository students;
    private final DepartmentRepository departments;
    private final ClassRoomRepository classes;
    private final PdfRenderer pdf;
    private final NotificationService notifications;
    private final AuditService audit;
    @Value("${app.public-base-url}") private String baseUrl;

    public BusPass request(RequestForm r) {
        Student s = guard.currentStudent(current.get());
        BusPass p = new BusPass();
        p.setStudentId(s.getId());
        p.setDepartmentId(s.getDepartmentId());
        p.setFromLocation(r.fromLocation().trim());
        p.setToLocation(r.toLocation().trim());
        p.setRoute(r.route().trim());
        p = passes.save(p);
        departments.findById(s.getDepartmentId()).ifPresent(d -> notifications.notify(d.getHodUserId(), "Bus pass request", s.getName()));
        return p;
    }

    public List<BusPass> list() {
        User u = current.get();
        return switch (u.getRole()) {
            case STUDENT -> passes.findByStudentIdOrderByCreatedAtDesc(guard.currentStudent(u).getId());
            case HOD -> passes.findByDepartmentIdOrderByCreatedAtDesc(u.getDepartmentId());
            case PRINCIPAL -> passes.findAllByOrderByCreatedAtDesc();
            default -> throw ApiException.forbidden("Not available for your role");
        };
    }

    public BusPass decide(String id, Decision d) {
        User u = current.get();
        BusPass p = passes.findById(id).orElseThrow(() -> ApiException.notFound("Pass request not found"));
        guard.requireRole(u, Role.HOD, Role.PRINCIPAL);
        guard.requireDepartmentAdmin(u, p.getDepartmentId());
        if (p.getStatus() != ApprovalStatus.PENDING) throw ApiException.conflict("Already decided");
        if (d.approve()) {
            LocalDate till = d.validTill() == null ? LocalDate.now().plusMonths(1) : d.validTill();
            if (till.isBefore(LocalDate.now()) || till.isAfter(LocalDate.now().plusYears(1))) throw ApiException.badRequest("Validity must be within one year");
            p.setStatus(ApprovalStatus.APPROVED);
            p.setValidFrom(LocalDate.now());
            p.setValidTill(till);
            p.setPassNumber("BP-" + LocalDate.now().getYear() + "-" + (100000 + RNG.nextInt(900000)));
            p.setQrToken(UUID.randomUUID().toString().replace("-", ""));
        } else p.setStatus(ApprovalStatus.REJECTED);
        p.setDecidedBy(u.getId());
        final BusPass saved = passes.save(p);
        students.findById(saved.getStudentId()).ifPresent(s -> notifications.notify(s.getUserId(), "Bus pass " + saved.getStatus(), saved.getRoute()));
        audit.log(u, "BUS_PASS_" + saved.getStatus(), "BusPass", id, null);
        return saved;
    }

    public byte[] pdf(String id) {
        User u = current.get();
        BusPass p = passes.findById(id).orElseThrow(() -> ApiException.notFound("Pass not found"));
        Student s = guard.viewableStudent(u, p.getStudentId());
        if (p.getStatus() != ApprovalStatus.APPROVED) throw ApiException.conflict("Pass is not approved yet");
        ClassRoom c = classes.findById(s.getClassId()).orElseThrow();
        String dept = departments.findById(s.getDepartmentId()).map(Department::getName).orElse("");
        return pdf.busPass(new CardData("Pass No", p.getPassNumber(), s.getName(), s.getRegistrationNumber(), dept, c.getDisplayName(),
                p.getValidFrom() + " to " + p.getValidTill(), baseUrl + "/verify/pass/" + p.getQrToken(), s.getPhotoFile(), null, null,
                p.getFromLocation() + " - " + p.getToLocation()));
    }
}
