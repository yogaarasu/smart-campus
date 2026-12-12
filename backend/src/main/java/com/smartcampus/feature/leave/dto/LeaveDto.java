package com.smartcampus.feature.leave.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public final class LeaveDto {
    private LeaveDto() {}
    public record Form(@NotNull LocalDate fromDate, @NotNull LocalDate toDate, @NotBlank @Size(max = 500) String reason) {}
    public record Decision(boolean approve) {}
}
