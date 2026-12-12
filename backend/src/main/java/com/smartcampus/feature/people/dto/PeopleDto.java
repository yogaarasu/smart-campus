package com.smartcampus.feature.people.dto;

import com.smartcampus.common.PasswordRules;
import com.smartcampus.model.enums.Role;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public final class PeopleDto {
    private PeopleDto() {}
    private static final String USERNAME = "^[A-Za-z0-9._-]{3,40}$";

    public record StaffRequest(@NotBlank String departmentId,
                               @NotBlank @Pattern(regexp = USERNAME) String username,
                               @NotBlank @Size(max = 120) String fullName,
                               @Email String email,
                               @NotBlank @Size(max = 30) String employeeId,
                               @NotNull Role role,
                               @Size(max = 80) String designation,
                               @Size(max = 20) String phone,
                               @Size(max = 120) String qualification,
                               @NotBlank @Pattern(regexp = PasswordRules.PATTERN, message = PasswordRules.MESSAGE) String password) {}

    public record StudentRequest(@NotBlank String classId,
                                 @NotBlank @Pattern(regexp = "^[A-Za-z0-9]{4,30}$", message = "Registration number: 4-30 letters/digits") String registrationNumber,
                                 @NotBlank @Size(max = 120) String name,
                                 @Email String email,
                                 @Size(max = 20) String phone,
                                 @Size(max = 120) String parentName,
                                 @Size(max = 300) String address,
                                 @Size(max = 5) String bloodGroup,
                                 LocalDate dob,
                                 @NotBlank @Pattern(regexp = PasswordRules.PATTERN, message = PasswordRules.MESSAGE) String password) {}

    public record StudentUpdate(@NotBlank @Size(max = 120) String name, @Email String email, @Size(max = 20) String phone,
                                @Size(max = 120) String parentName, @Size(max = 300) String address,
                                @Size(max = 5) String bloodGroup, LocalDate dob) {}

    public record SubjectRequest(@NotBlank String departmentId,
                                 @NotBlank @Size(max = 20) String code,
                                 @NotBlank @Size(max = 120) String name) {}

    public record SubjectAssignRequest(@NotBlank String classId, @NotBlank String subjectId, @NotBlank String staffUserId) {}
}
