package com.smartcampus.feature.attendance.controller;

import com.smartcampus.feature.attendance.dto.AttendanceDto.*;
import com.smartcampus.feature.attendance.service.*;
import com.smartcampus.model.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.util.*;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {
    private final GrantPermissionService grant;
    private final RevokePermissionService revoke;
    private final ListPermissionsService permissions;
    private final MarkAttendanceService mark;
    private final CorrectAttendanceService correct;
    private final ClassDayOverviewService overview;
    private final AttendanceReportService reports;

    @PostMapping("/permissions") public AttendancePermission grant(@Valid @RequestBody GrantRequest r) { return grant.grant(r); }
    @DeleteMapping("/permissions/{id}") public void revoke(@PathVariable String id) { revoke.revoke(id); }
    @GetMapping("/permissions/class/{classId}") public List<AttendancePermission> byClass(@PathVariable String classId) { return permissions.forClass(classId); }
    @GetMapping("/permissions/me") public List<AttendancePermission> mine() { return permissions.mine(); }

    @PostMapping("/mark") public Map<String, Integer> mark(@Valid @RequestBody MarkRequest r) { return Map.of("saved", mark.mark(r)); }
    @PutMapping("/records/{id}") public AttendanceRecord correct(@PathVariable String id, @Valid @RequestBody CorrectRequest r) { return correct.correct(id, r); }

    @GetMapping("/class/{classId}/day")
    public List<PeriodOverview> day(@PathVariable String classId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) { return overview.overview(classId, date); }

    @GetMapping("/class/{classId}/period")
    public List<AttendanceRecord> period(@PathVariable String classId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date, @RequestParam int period) { return reports.periodRecords(classId, date, period); }

    @GetMapping("/class/{classId}/monthly")
    public List<StudentSummary> monthly(@PathVariable String classId, @RequestParam String month) { return reports.classMonthly(classId, YearMonth.parse(month)); }

    @GetMapping("/student/{studentId}/summary")
    public StudentSummary summary(@PathVariable String studentId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) { return reports.studentSummary(studentId, from, to); }

    @GetMapping("/student/{studentId}/records")
    public List<AttendanceRecord> records(@PathVariable String studentId, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) { return reports.studentRecords(studentId, from, to); }
}
