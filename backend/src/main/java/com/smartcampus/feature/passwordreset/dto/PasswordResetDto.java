package com.smartcampus.feature.passwordreset.dto;

import com.smartcampus.common.PasswordRules;
import com.smartcampus.model.enums.Role;
import jakarta.validation.constraints.*;

import java.time.Instant;

public final class PasswordResetDto {
    private PasswordResetDto() {}

    /** identifier: employee ID for staff and HOD; date of birth (yyyy-MM-dd) or registered phone for students. */
    public record ForgotRequest(@NotBlank @Size(max = 64) String username, @NotBlank @Size(max = 40) String identifier) {}

    public record CompleteRequest(@NotBlank @Size(max = 64) String username, @NotBlank @Size(max = 20) String code,
                                  @NotBlank @Pattern(regexp = PasswordRules.PATTERN, message = PasswordRules.MESSAGE) String newPassword) {}

    public record DecisionRequest(boolean approve) {}

    public record IssueRequest(@NotBlank @Size(max = 64) String username) {}

    /** The code is shown to the approver once; they pass it to the user in person or by phone. */
    public record CodeResponse(String username, String code, int validMinutes) {}

    public record RequestView(String id, String username, String fullName, Role role, Instant createdAt) {}
}
