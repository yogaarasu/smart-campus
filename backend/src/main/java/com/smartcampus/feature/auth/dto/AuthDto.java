package com.smartcampus.feature.auth.dto;

import com.smartcampus.common.PasswordRules;
import com.smartcampus.model.enums.Role;
import jakarta.validation.constraints.*;

public final class AuthDto {
    private AuthDto() {}

    public record LoginRequest(@NotBlank @Size(max = 64) String username, @NotBlank @Size(max = 72) String password) {}

    public record UserView(String id, String username, String fullName, Role role,
                           String departmentId, String profileId, String classId) {}

    public record LoginResponse(String token, UserView user) {}

    public record ChangePasswordRequest(@NotBlank String currentPassword,
                                        @NotBlank @Pattern(regexp = PasswordRules.PATTERN, message = PasswordRules.MESSAGE) String newPassword) {}
}
