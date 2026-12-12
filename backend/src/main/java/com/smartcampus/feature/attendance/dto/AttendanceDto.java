package com.smartcampus.feature.attendance.dto;

import com.smartcampus.model.enums.AttendanceStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public final class AttendanceDto {
    private AttendanceDto() {}

    public record GrantRequest(@NotBlank String classId, @NotBlank String staffUserId, @Min(1) @Max(5) int period, LocalDate date) {}

    public record Entry(@NotBlank String studentId, @NotNull AttendanceStatus status) {}

    public record MarkRequest(@NotBlank String classId, @NotNull LocalDate date, @Min(1) @Max(5) int period,
                              @NotEmpty @Size(max = 300) List<@Valid Entry> entries) {}

    public record CorrectRequest(@NotNull AttendanceStatus status, @NotBlank @Size(max = 300) String reason) {}

    /** state: SUBMITTED, PENDING, STAFF_ABSENT, CLASS_CANCELLED, FREE_HOUR, NO_CLASS */
    public record PeriodOverview(int period, String subjectName, String staffName, String state, long marked, long total, String note) {}

    public record StudentSummary(String studentId, String name, String registrationNumber,
                                 long attended, long total, double percentage) {}
}
