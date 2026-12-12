package com.smartcampus.feature.leave.service;

import com.smartcampus.common.*;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.leave.dto.LeaveDto.*;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class LeaveService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final LeaveRequestRepository leaves;
    private final StudentRepository students;
    private final ClassRoomRepository classes;
    private final DepartmentRepository departments;
    private final NotificationService notifications;
    private final AuditService audit;

    public LeaveRequest apply(Form f) {
        User u = current.get();
        if (u.getRole() == Role.PRINCIPAL) throw ApiException.forbidden("Principal does not apply for leave here");
        if (f.toDate().isBefore(f.fromDate())) throw ApiException.badRequest("To date must not be before from date");
        LeaveRequest l = new LeaveRequest();
        l.setRequesterUserId(u.getId());
        l.setRequesterName(u.getFullName());
        l.setRequesterRole(u.getRole());
        l.setDepartmentId(u.getDepartmentId());
        l.setFromDate(f.fromDate());
        l.setToDate(f.toDate());
        l.setReason(f.reason());
        String approverId = null;
        if (u.getRole() == Role.STUDENT) {
            Student s = guard.currentStudent(u);
            l.setClassId(s.getClassId());
            approverId = classes.findById(s.getClassId()).map(ClassRoom::getTutorUserId).orElse(null);
        } else if (u.getRole() != Role.HOD) {
            approverId = departments.findById(u.getDepartmentId()).map(Department::getHodUserId).orElse(null);
        }
        l = leaves.save(l);
        notifications.notify(approverId, "Leave request", u.getFullName());
        return l;
    }

    public List<LeaveRequest> list() {
        User u = current.get();
        switch (u.getRole()) {
            case PRINCIPAL:
                return leaves.findAllByOrderByCreatedAtDesc();
            case HOD:
                return leaves.findByDepartmentIdOrderByCreatedAtDesc(u.getDepartmentId());
            case TUTOR: {
                List<LeaveRequest> out = new ArrayList<>(leaves.findByRequesterUserIdOrderByCreatedAtDesc(u.getId()));
                for (ClassRoom c : classes.findByTutorUserId(u.getId())) out.addAll(leaves.findByClassIdOrderByCreatedAtDesc(c.getId()));
                return out;
            }
            default:
                return leaves.findByRequesterUserIdOrderByCreatedAtDesc(u.getId());
        }
    }

    public LeaveRequest decide(String id, Decision d) {
        User u = current.get();
        LeaveRequest l = leaves.findById(id).orElseThrow(() -> ApiException.notFound("Leave request not found"));
        if (l.getStatus() != ApprovalStatus.PENDING) throw ApiException.conflict("Already decided");
        if (l.getRequesterUserId().equals(u.getId())) throw ApiException.forbidden("You cannot decide your own leave");
        switch (l.getRequesterRole()) {
            case STUDENT -> guard.manageableClass(u, l.getClassId());
            case HOD -> guard.requireRole(u, Role.PRINCIPAL);
            default -> guard.requireDepartmentAdmin(u, l.getDepartmentId());
        }
        l.setStatus(d.approve() ? ApprovalStatus.APPROVED : ApprovalStatus.REJECTED);
        l.setDecidedBy(u.getId());
        l = leaves.save(l);
        notifications.notify(l.getRequesterUserId(), "Leave " + l.getStatus(), l.getFromDate() + " to " + l.getToDate());
        audit.log(u, "LEAVE_" + l.getStatus(), "LeaveRequest", id, null);
        return l;
    }
}
