package com.smartcampus.feature.announcement.dto;

import com.smartcampus.model.enums.AnnouncementScope;
import jakarta.validation.constraints.*;

public final class AnnouncementDto {
    private AnnouncementDto() {}

    /** scopeId: department id for DEPARTMENT, class id for CLASS, ignored for COLLEGE. */
    public record CreateRequest(@NotNull AnnouncementScope scope, String scopeId,
                                @NotBlank @Size(max = 150) String title, @NotBlank @Size(max = 3000) String body) {}
}
