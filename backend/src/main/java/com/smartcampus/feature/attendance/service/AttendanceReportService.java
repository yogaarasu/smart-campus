package com.smartcampus.feature.attendance.service;

import com.smartcampus.feature.attendance.dto.AttendanceDto.StudentSummary;
import com.smartcampus.model.*;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceReportService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final StudentRepository students;
    private final AttendanceRecordRepository records;
    private final NeutralPeriods neutral;
    private final AttendanceMath math;

    /** Per-student attendance percentage for a class and month (tutor, HOD, principal). */
    public List<StudentSummary> classMonthly(String classId, YearMonth month) {
        guard.manageableClass(current.get(), classId);
        LocalDate from = month.atDay(1), to = month.atEndOfMonth();
        Set<String> skip = neutral.neutralKeys(classId, from, to);
        Map<String, List<AttendanceRecord>> byStudent = records.findByClassIdAndDateBetween(classId, from, to).stream()
                .collect(Collectors.groupingBy(AttendanceRecord::getStudentId));
        return students.findByClassId(classId).stream()
                .map(s -> math.summarize(s, byStudent.getOrDefault(s.getId(), List.of()), skip))
                .sorted(Comparator.comparing(StudentSummary::registrationNumber)).toList();
    }

    /** One student's summary for a date range. Students can only request their own record. */
    public StudentSummary studentSummary(String studentId, LocalDate from, LocalDate to) {
        Student s = guard.viewableStudent(current.get(), studentId);
        Set<String> skip = neutral.neutralKeys(s.getClassId(), from, to);
        return math.summarize(s, records.findByStudentIdAndDateBetween(s.getId(), from, to), skip);
    }

    public List<AttendanceRecord> studentRecords(String studentId, LocalDate from, LocalDate to) {
        Student s = guard.viewableStudent(current.get(), studentId);
        return records.findByStudentIdAndDateBetween(s.getId(), from, to);
    }

    /** Roster + existing marks for one period; used by the marking screen. */
    public List<AttendanceRecord> periodRecords(String classId, LocalDate date, int period) {
        var u = current.get();
        ClassRoom c = guard.classOrThrow(classId);
        guard.requirePeriodAccess(u, c, period, date);
        return records.findByClassIdAndDateAndPeriod(classId, date, period);
    }
}
