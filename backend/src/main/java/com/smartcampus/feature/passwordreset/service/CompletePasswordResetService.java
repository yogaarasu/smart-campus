package com.smartcampus.feature.passwordreset.service;

import com.smartcampus.common.*;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.auth.service.LoginAttemptLimiter;
import com.smartcampus.feature.passwordreset.dto.PasswordResetDto.CompleteRequest;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.ResetStatus;
import com.smartcampus.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/** Public step 2: user enters the code their approver gave them and chooses a new password. */
@Service
@RequiredArgsConstructor
public class CompletePasswordResetService {
    private static final int MAX_ATTEMPTS = 5;
    private final UserRepository users;
    private final PasswordResetRequestRepository resets;
    private final PasswordEncoder encoder;
    private final SimpleRateLimiter limiter;
    private final LoginAttemptLimiter loginLimiter;
    private final AuditService audit;

    public void complete(CompleteRequest r, String ip) {
        String username = r.username().trim();
        limiter.hit("reset-ip:" + ip, 30, Duration.ofMinutes(15));
        limiter.hit("reset-user:" + username.toLowerCase(), 10, Duration.ofMinutes(15));
        ApiException invalid = ApiException.badRequest("The code is wrong or has expired. Ask your approver for a new code");

        User u = users.findByUsername(username).filter(User::isActive).orElseThrow(() -> invalid);
        PasswordResetRequest p = resets.findFirstByUserIdAndStatusOrderByCreatedAtDesc(u.getId(), ResetStatus.APPROVED).orElseThrow(() -> invalid);

        if (p.getCodeExpiresAt() == null || p.getCodeExpiresAt().isBefore(Instant.now())) {
            p.setStatus(ResetStatus.EXPIRED);
            resets.save(p);
            throw invalid;
        }
        if (!encoder.matches(ResetCodeFactory.normalize(r.code()), p.getCodeHash())) {
            p.setAttempts(p.getAttempts() + 1);
            if (p.getAttempts() >= MAX_ATTEMPTS) p.setStatus(ResetStatus.EXPIRED);
            resets.save(p);
            throw invalid;
        }
        u.setPasswordHash(encoder.encode(r.newPassword()));
        users.save(u);
        p.setStatus(ResetStatus.USED);
        p.setCodeHash(null);
        resets.save(p);
        loginLimiter.clear(u.getUsername());
        audit.log(u, "PASSWORD_RESET_COMPLETED", "User", u.getId(), null);
    }
}
