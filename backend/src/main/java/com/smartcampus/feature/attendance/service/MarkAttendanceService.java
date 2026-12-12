package com.smartcampus.feature.attendance.service;

import com.smartcampus.common.*;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.attendance.dto.AttendanceDto.*;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MarkAttendanceService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final Clock clock;
    private final StudentRepository students;
    private final TimetableRepository timetables;
    private final AttendanceRecordRepository records;
    private final NeutralPeriods neutral;
    private final AuditService audit;

    public int mark(MarkRequest r) {
        User actor = current.get();
        ClassRoom c = guard.classOrThrow(r.classId());
        guard.requirePeriodAccess(actor, c, r.period(), r.date());
        if (r.date().isAfter(clock.today())) throw ApiException.badRequest("Cannot mark attendance for a future date");

        var latest = neutral.latest(c.getId(), r.date(), r.date()).get(NeutralPeriods.key(r.date(), r.period()));
        if (neutral.isNeutral(latest))
            throw ApiException.conflict("This period is marked '" + latest.getType() + "'. Students are not marked absent for it");

        Map<String, Student> roster = students.findByClassId(c.getId()).stream().collect(Collectors.toMap(Student::getId, s -> s));
        String subjectId = timetables.findByClassIdAndDayOfWeekAndPeriod(c.getId(), r.date().getDayOfWeek(), r.period())
                .map(Timetable::getSubjectId).orElse(null);
        boolean privileged = actor.getRole() == Role.HOD || guard.isTutorOf(actor, c);

        int saved = 0;
        for (Entry e : r.entries()) {
            if (!roster.containsKey(e.studentId())) throw ApiException.badRequest("Student does not belong to this class");
            AttendanceRecord rec = records.findByClassIdAndStudentIdAndDateAndPeriod(c.getId(), e.studentId(), r.date(), r.period()).orElse(null);
            if (rec == null) {
                rec = new AttendanceRecord();
                rec.setClassId(c.getId());
                rec.setStudentId(e.studentId());
                rec.setDate(r.date());
                rec.setPeriod(r.period());
            } else {
                if (!privileged && !actor.getId().equals(rec.getMarkedBy()))
                    throw ApiException.forbidden("This period was submitted by someone else. Ask the tutor to correct it");
                if (rec.getStatus() == e.status()) continue;
                rec.getHistory().add(Map.of("at", Instant.now().toString(), "by", actor.getFullName(),
                        "from", rec.getStatus().name(), "to", e.status().name(), "reason", "Resubmitted"));
            }
            rec.setStatus(e.status());
            rec.setSubjectId(subjectId);
            rec.setMarkedBy(actor.getId());
            rec.setMarkedAt(Instant.now());
            records.save(rec);
            saved++;
        }
        audit.log(actor, "MARK_ATTENDANCE", "ClassRoom", c.getId(), r.date() + " P" + r.period() + " (" + saved + " changed)");
        return saved;
    }
}
