package com.smartcampus.feature.org.dto;

import com.smartcampus.common.PasswordRules;
import com.smartcampus.model.enums.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public final class OrgDto {
    private OrgDto() {}

    public record DepartmentRequest(@NotBlank @Size(max = 120) String name,
                                    @NotBlank @Pattern(regexp = "^[A-Za-z0-9]{2,10}$", message = "Code: 2-10 letters/digits") String code) {}

    public record HodRequest(@NotBlank @Pattern(regexp = "^[A-Za-z0-9._-]{3,40}$", message = "Invalid username") String username,
                             @NotBlank @Size(max = 120) String fullName,
                             @Email String email,
                             @NotBlank String employeeId,
                             @NotBlank @Pattern(regexp = PasswordRules.PATTERN, message = PasswordRules.MESSAGE) String password) {}

    public record ProgrammeRequest(@NotBlank String departmentId, @NotNull ProgrammeType type, @NotBlank @Size(max = 120) String name) {}

    public record SessionRequest(@NotBlank @Size(max = 20) String name, @NotNull LocalDate startDate, @NotNull LocalDate endDate) {}

    public record ClassRequest(@NotBlank String programmeId, @NotBlank String sessionId,
                               @Min(1) @Max(6) int studyYear, @NotNull Shift shift,
                               @NotBlank @Size(max = 10) String section) {}

    public record TutorRequest(@NotBlank String tutorUserId) {}
}
