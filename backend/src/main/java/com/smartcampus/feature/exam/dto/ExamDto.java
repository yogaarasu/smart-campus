package com.smartcampus.feature.exam.dto;

import com.smartcampus.model.enums.RequestStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public final class ExamDto {
    private ExamDto() {}

    public record ExamRequest(@NotBlank String classId, @Min(1) @Max(12) int semester,
                              @NotBlank @Size(max = 20) String subjectCode, @NotBlank @Size(max = 120) String subjectName,
                              @Min(0) @Max(500) int internalMax, @Min(0) @Max(500) int externalMax,
                              @Min(0) @Max(1000) int passMark, @NotBlank String markEntryStaffId) {}

    public record MarkEntry(@NotBlank String studentId, @Min(0) int internal, @Min(0) int external) {}

    public record SaveMarksRequest(@NotEmpty @Size(max = 300) List<@Valid MarkEntry> marks) {}

    public record ResultRow(String examId, int semester, String subjectCode, String subjectName,
                            int internal, int external, int total, int internalMax, int externalMax, int totalMax,
                            double percentage, String grade, boolean passed) {}

    public record ResultSummary(List<ResultRow> rows, long arrears, double overallPercentage) {}

    public record DiscrepancyRequest(@NotBlank String examId, @NotBlank @Size(max = 500) String message,
                                     @Min(0) int claimedInternal, @Min(0) int claimedExternal) {}

    public record ReviewRequest(@NotNull RequestStatus status, @Size(max = 300) String note) {}
}
