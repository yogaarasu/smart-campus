package com.smartcampus.feature.classupdate.dto;

import com.smartcampus.model.enums.ClassUpdateType;
import jakarta.validation.constraints.*;

public final class ClassUpdateDto {
    private ClassUpdateDto() {}

    public record PostRequest(@NotBlank String classId, @Min(1) @Max(5) int period, @NotNull ClassUpdateType type,
                              @Size(max = 300) String message, String substituteStaffUserId) {}
}
