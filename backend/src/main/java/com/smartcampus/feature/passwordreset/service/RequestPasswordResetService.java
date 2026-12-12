package com.smartcampus.feature.passwordreset.service;

import com.smartcampus.common.*;
import com.smartcampus.feature.passwordreset.dto.PasswordResetDto.ForgotRequest;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import com.smartcampus.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;

/**
 * Public step 1. The answer is always the same, so nobody can discover which usernames exist.
 * A request is created only if the identity details match the college records.
 */
@Service
@RequiredArgsConstructor
public class RequestPasswordResetService {
    private final UserRepository users;
    private final StudentRepository students;
    private final StaffProfileRepository staff;
    private final ClassRoomRepository classes;
    private final DepartmentRepository departments;
    private final PasswordResetRequestRepository resets;
    private final NotificationService notifications;
    private final SimpleRateLimiter limiter;
    private final AuditService audit;

    public void request(ForgotRequest r, String ip) {
        String username = r.username().trim();
        limiter.hit("forgot-ip:" + ip, 20, Duration.ofHours(1));
        limiter.hit("forgot-user:" + username.toLowerCase(), 5, Duration.ofHours(1));

        User u = users.findByUsername(username).filter(User::isActive).orElse(null);
        if (u == null || u.getRole() == Role.PRINCIPAL || !identityMatches(u, r.identifier().trim())) return;
        if (!resets.findByUserIdAndStatusIn(u.getId(), List.of(ResetStatus.PENDING, ResetStatus.APPROVED)).isEmpty()) return;

        PasswordResetRequest p = new PasswordResetRequest();
        p.setUserId(u.getId());
        p.setUsername(u.getUsername());
        p.setFullName(u.getFullName());
        p.setRole(u.getRole());
        p.setDepartmentId(u.getDepartmentId());
        Set<String> approvers = new LinkedHashSet<>();
        if (u.getRole() == Role.STUDENT) {
            students.findByUserId(u.getId()).ifPresent(s -> {
                p.setClassId(s.getClassId());
                classes.findById(s.getClassId()).ifPresent(c -> approvers.add(c.getTutorUserId()));
            });
        }
        if (u.getRole() == Role.HOD) users.findByRole(Role.PRINCIPAL).forEach(x -> approvers.add(x.getId()));
        else departments.findById(u.getDepartmentId()).ifPresent(d -> approvers.add(d.getHodUserId()));
        approvers.remove(null);

        resets.save(p);
        notifications.notifyMany(approvers, "Password reset request", u.getFullName() + " (" + u.getUsername() + ") needs a password reset");
        audit.log(u, "PASSWORD_RESET_REQUESTED", "User", u.getId(), null);
    }

    private boolean identityMatches(User u, String given) {
        String g = given.trim();
        if (u.getRole() == Role.STUDENT) {
            return students.findByUserId(u.getId()).map(s -> {
                boolean dob = s.getDob() != null && s.getDob().toString().equals(g);
                String phone = s.getPhone() == null ? "" : s.getPhone().replaceAll("\\D", "");
                String digits = g.replaceAll("\\D", "");
                return dob || (phone.length() >= 6 && phone.equals(digits));
            }).orElse(false);
        }
        return staff.findByUserId(u.getId()).map(p -> p.getEmployeeId() != null && p.getEmployeeId().equalsIgnoreCase(g)).orElse(false);
    }
}
