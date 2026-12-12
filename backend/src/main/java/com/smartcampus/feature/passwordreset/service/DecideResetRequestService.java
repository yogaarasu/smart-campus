package com.smartcampus.feature.passwordreset.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.passwordreset.dto.PasswordResetDto.CodeResponse;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.ResetStatus;
import com.smartcampus.repository.*;
import com.smartcampus.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DecideResetRequestService {
    private final CurrentUser current;
    private final ResetAuthority authority;
    private final ResetCodeFactory codes;
    private final PasswordResetRequestRepository resets;
    private final UserRepository users;
    private final AuditService audit;

    /** Approve returns the one-time code (shown once). Reject returns null. */
    public CodeResponse decide(String id, boolean approve) {
        User approver = current.get();
        PasswordResetRequest r = resets.findById(id).orElseThrow(() -> ApiException.notFound("Request not found"));
        User target = users.findById(r.getUserId()).orElseThrow(() -> ApiException.notFound("User not found"));
        authority.require(approver, target);
        if (r.getStatus() != ResetStatus.PENDING) throw ApiException.conflict("This request was already handled");

        CodeResponse out = null;
        if (approve) out = codes.approve(r, approver.getId());
        else { r.setStatus(ResetStatus.REJECTED); r.setDecidedBy(approver.getId()); }
        resets.save(r);
        audit.log(approver, approve ? "PASSWORD_RESET_APPROVED" : "PASSWORD_RESET_REJECTED", "User", target.getId(), target.getUsername());
        return out;
    }
}
