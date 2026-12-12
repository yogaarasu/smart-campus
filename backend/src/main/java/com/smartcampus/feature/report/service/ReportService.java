package com.smartcampus.feature.report.service;

import com.smartcampus.feature.attendance.dto.AttendanceDto.StudentSummary;
import com.smartcampus.feature.attendance.service.AttendanceReportService;
import com.smartcampus.feature.report.dto.ReportDto.*;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final DepartmentRepository departments;
    private final StudentRepository students;
    private final StaffProfileRepository staff;
    private final ClassRoomRepository classes;
    private final UserRepository users;
    private final AttendanceReportService attendance;

    public List<DepartmentStat> college() {
        guard.requireRole(current.get(), Role.PRINCIPAL);
        return departments.findAll().stream().map(d -> new DepartmentStat(d.getId(), d.getName(), d.getCode(),
                students.countByDepartmentId(d.getId()), staff.countByDepartmentId(d.getId()), classes.countByDepartmentId(d.getId()))).toList();
    }

    public List<ClassStat> department(String departmentId) {
        guard.requireDepartmentAdmin(current.get(), departmentId);
        YearMonth now = YearMonth.now();
        return classes.findByDepartmentId(departmentId).stream().map(c -> {
            List<StudentSummary> s = attendance.classMonthly(c.getId(), now);
            double avg = s.stream().filter(x -> x.total() > 0).mapToDouble(StudentSummary::percentage).average().orElse(0);
            String tutor = c.getTutorUserId() == null ? "Not assigned" : users.findById(c.getTutorUserId()).map(u -> u.getFullName()).orElse("Not assigned");
            return new ClassStat(c.getId(), c.getDisplayName(), tutor, s.size(), Math.round(avg * 100) / 100.0);
        }).toList();
    }
}
