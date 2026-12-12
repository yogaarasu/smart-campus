package com.smartcampus.feature.passwordreset.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.passwordreset.dto.PasswordResetDto.CodeResponse;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IssueResetCodeService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final ResetAuthority authority;
    private final ResetCodeFactory codes;
    private final UserRepository users;
    private final StudentRepository students;
    private final PasswordResetRequestRepository resets;
    private final AuditService audit;

    /** Approver-initiated reset (for example a student with no date of birth on file). Replaces any open request. */
    public CodeResponse issue(String username) {
        User approver = current.get();
        guard.requireRole(approver, Role.PRINCIPAL, Role.HOD, Role.TUTOR);
        User target = users.findByUsername(username.trim()).filter(User::isActive)
                .orElseThrow(() -> ApiException.notFound("No active user with that username"));
        authority.require(approver, target);

        resets.findByUserIdAndStatusIn(target.getId(), List.of(ResetStatus.PENDING, ResetStatus.APPROVED)).forEach(old -> {
            old.setStatus(ResetStatus.EXPIRED);
            resets.save(old);
        });
        PasswordResetRequest r = new PasswordResetRequest();
        r.setUserId(target.getId());
        r.setUsername(target.getUsername());
        r.setFullName(target.getFullName());
        r.setRole(target.getRole());
        r.setDepartmentId(target.getDepartmentId());
        if (target.getRole() == Role.STUDENT) students.findByUserId(target.getId()).ifPresent(s -> r.setClassId(s.getClassId()));
        CodeResponse out = codes.approve(r, approver.getId());
        resets.save(r);
        audit.log(approver, "PASSWORD_RESET_ISSUED", "User", target.getId(), target.getUsername());
        return out;
    }
}
