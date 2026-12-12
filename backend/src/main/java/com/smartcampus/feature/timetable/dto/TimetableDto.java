package com.smartcampus.feature.timetable.dto;

import com.smartcampus.model.Timetable;
import jakarta.validation.constraints.*;

import java.time.*;
import java.util.List;

public final class TimetableDto {
    private TimetableDto() {}

    public record EntryRequest(@NotBlank String classId, @NotNull DayOfWeek dayOfWeek,
                               @Min(1) @Max(5) int period, @NotBlank String subjectId, @NotBlank String staffUserId,
                               @NotNull LocalTime startTime, @NotNull LocalTime endTime) {}

    public record NowNext(Timetable current, Timetable next, List<Timetable> today) {}
}
