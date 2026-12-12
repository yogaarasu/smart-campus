package com.smartcampus.feature.timetable.service;

import com.smartcampus.common.Clock;
import com.smartcampus.feature.timetable.dto.TimetableDto.NowNext;
import com.smartcampus.model.*;
import com.smartcampus.repository.TimetableRepository;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ViewTimetableService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final TimetableRepository timetables;
    private final Clock clock;

    public List<Timetable> week(String classId) {
        guard.viewableClass(current.get(), classId);
        return timetables.findByClassId(classId).stream()
                .sorted(Comparator.comparing(Timetable::getDayOfWeek).thenComparing(Timetable::getPeriod)).toList();
    }

    /** Current-hour and next-hour subject/staff for the class, based on campus-local time. */
    public NowNext nowNext(String classId) {
        guard.viewableClass(current.get(), classId);
        List<Timetable> today = timetables.findByClassIdAndDayOfWeekOrderByPeriod(classId, clock.today().getDayOfWeek());
        LocalTime now = clock.now();
        Timetable cur = today.stream().filter(t -> !now.isBefore(t.getStartTime()) && now.isBefore(t.getEndTime())).findFirst().orElse(null);
        Timetable next = today.stream().filter(t -> t.getStartTime().isAfter(now)).findFirst().orElse(null);
        return new NowNext(cur, next, today);
    }

    /** Staff view: all slots taught by the signed-in staff member. */
    public List<Timetable> mine() {
        return timetables.findByStaffUserId(current.get().getId());
    }
}
