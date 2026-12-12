package com.smartcampus.feature.attendance.service;

import com.smartcampus.feature.attendance.dto.AttendanceDto.PeriodOverview;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.ClassUpdateType;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ClassDayOverviewService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final TimetableRepository timetables;
    private final AttendanceRecordRepository records;
    private final StudentRepository students;
    private final NeutralPeriods neutral;

    /** Tutor/HOD monitor: status of all five hours for a date. */
    public List<PeriodOverview> overview(String classId, LocalDate date) {
        guard.manageableClass(current.get(), classId);
        long total = students.countByClassId(classId);
        Map<Integer, Timetable> slots = new HashMap<>();
        timetables.findByClassIdAndDayOfWeekOrderByPeriod(classId, date.getDayOfWeek()).forEach(t -> slots.put(t.getPeriod(), t));
        Map<Integer, Long> marked = new HashMap<>();
        records.findByClassIdAndDate(classId, date).forEach(r -> marked.merge(r.getPeriod(), 1L, Long::sum));
        var latest = neutral.latest(classId, date, date);

        List<PeriodOverview> out = new ArrayList<>();
        for (int p = 1; p <= 5; p++) {
            Timetable t = slots.get(p);
            ClassUpdate u = latest.get(NeutralPeriods.key(date, p));
            long m = marked.getOrDefault(p, 0L);
            String state, note = u == null ? null : u.getMessage();
            if (neutral.isNeutral(u)) state = u.getType() == ClassUpdateType.NOT_COMING_TODAY ? "STAFF_ABSENT"
                    : u.getType() == ClassUpdateType.CLASS_CANCELLED ? "CLASS_CANCELLED" : "FREE_HOUR";
            else if (m > 0) state = "SUBMITTED";
            else state = t == null ? "NO_CLASS" : "PENDING";
            out.add(new PeriodOverview(p, t == null ? null : t.getSubjectName(), t == null ? null : t.getStaffName(), state, m, total, note));
        }
        return out;
    }
}
