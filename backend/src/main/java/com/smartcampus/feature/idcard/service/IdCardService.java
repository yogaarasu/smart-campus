package com.smartcampus.feature.idcard.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.feature.document.PdfRenderer;
import com.smartcampus.feature.document.PdfRenderer.CardData;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IdCardService {
    private static final SecureRandom RNG = new SecureRandom();
    private final CurrentUser current;
    private final AccessGuard guard;
    private final IdCardRepository cards;
    private final DepartmentRepository departments;
    private final ClassRoomRepository classes;
    private final StaffProfileRepository staff;
    private final AcademicSessionRepository sessions;
    private final PdfRenderer pdf;
    private final AuditService audit;
    @Value("${app.public-base-url}") private String baseUrl;

    /** Student issues their own temporary card; tutor/HOD can issue for students they manage. */
    public IdCard issue(String studentIdOrMe) {
        User u = current.get();
        Student s = "me".equals(studentIdOrMe) ? guard.currentStudent(u)
                : (u.getRole() == Role.STUDENT ? guard.viewableStudent(u, studentIdOrMe) : guard.manageableStudent(u, studentIdOrMe));
        return cards.findByStudentId(s.getId()).orElseGet(() -> {
            Department d = departments.findById(s.getDepartmentId()).orElseThrow();
            ClassRoom c = classes.findById(s.getClassId()).orElseThrow();
            IdCard card = new IdCard();
            card.setStudentId(s.getId());
            card.setIdNumber(d.getCode() + "-" + s.getRegistrationNumber() + "-" + (1000 + RNG.nextInt(9000)));
            card.setQrToken(UUID.randomUUID().toString().replace("-", ""));
            card.setValidFrom(LocalDate.now());
            card.setValidTill(sessions.findById(c.getSessionId()).map(AcademicSession::getEndDate).orElse(LocalDate.now().plusYears(1)));
            card.setIssuedBy(u.getId());
            audit.log(u, "ISSUE_ID_CARD", "IdCard", s.getId(), card.getIdNumber());
            return cards.save(card);
        });
    }

    public byte[] pdf(String studentIdOrMe) {
        IdCard card = issue(studentIdOrMe);
        Student s = guardStudent(card.getStudentId());
        Department d = departments.findById(s.getDepartmentId()).orElseThrow();
        String hodSig = d.getHodUserId() == null ? null : staff.findByUserId(d.getHodUserId()).map(StaffProfile::getSignatureFile).orElse(null);
        ClassRoom c = classes.findById(s.getClassId()).orElseThrow();
        return pdf.idCard(new CardData("ID No", card.getIdNumber(), s.getName(), s.getRegistrationNumber(), d.getName(),
                c.getDisplayName(), card.getValidFrom() + " to " + card.getValidTill(),
                baseUrl + "/verify/id/" + card.getQrToken(), s.getPhotoFile(), s.getSignatureFile(), hodSig, null));
    }

    private Student guardStudent(String id) { return guard.viewableStudent(current.get(), id); }
}
