package com.smartcampus.feature.buspass.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public final class BusPassDto {
    private BusPassDto() {}

    public record RequestForm(@NotBlank @Size(max = 80) String fromLocation, @NotBlank @Size(max = 80) String toLocation,
                              @NotBlank @Size(max = 200) String route) {}

    public record Decision(boolean approve, LocalDate validTill) {}
}
