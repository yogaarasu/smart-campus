package com.smartcampus.feature.passwordreset.service;

import com.smartcampus.feature.passwordreset.dto.PasswordResetDto.CodeResponse;
import com.smartcampus.model.PasswordResetRequest;
import com.smartcampus.model.enums.ResetStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;

/** Creates the one-time code (8 characters, no look-alike letters) and stores only its hash. */
@Component
@RequiredArgsConstructor
public class ResetCodeFactory {
    public static final int VALID_MINUTES = 30;
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RNG = new SecureRandom();
    private final PasswordEncoder encoder;

    public static String normalize(String code) { return code.replaceAll("[^A-Za-z0-9]", "").toUpperCase(); }

    /** Marks the request APPROVED with a fresh code and returns the plain code for the approver. */
    public CodeResponse approve(PasswordResetRequest r, String approverId) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) sb.append(ALPHABET.charAt(RNG.nextInt(ALPHABET.length())));
        String code = sb.toString();
        r.setCodeHash(encoder.encode(code));
        r.setCodeExpiresAt(Instant.now().plus(Duration.ofMinutes(VALID_MINUTES)));
        r.setAttempts(0);
        r.setStatus(ResetStatus.APPROVED);
        r.setDecidedBy(approverId);
        return new CodeResponse(r.getUsername(), code.substring(0, 4) + "-" + code.substring(4), VALID_MINUTES);
    }
}
