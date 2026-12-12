package com.smartcampus.security;

import com.smartcampus.common.exception.ApiException;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Objects;

/**
 * All object-level authorization lives here (department isolation, class and period checks, own-record checks).
 * Every service calls these before touching data, which prevents IDOR and privilege escalation.
 */
@Component
@RequiredArgsConstructor
public class AccessGuard {
    private final ClassRoomRepository classes;
    private final StudentRepository students;
    private final SubjectAssignmentRepository subjectAssignments;
    private final AttendancePermissionRepository permissions;
    private final ExaminationRepository examinations;

    public void requireRole(User u, Role... roles) {
        if (!Arrays.asList(roles).contains(u.getRole())) throw ApiException.forbidden("Your role cannot do this");
    }

    public boolean sameDepartment(User u, String departmentId) {
        return u.getDepartmentId() != null && u.getDepartmentId().equals(departmentId);
    }

    /** Principal: any department. HOD: own department only. */
    public void requireDepartmentAdmin(User u, String departmentId) {
        if (u.getRole() == Role.PRINCIPAL) return;
        if (u.getRole() == Role.HOD && sameDepartment(u, departmentId)) return;
        throw ApiException.forbidden("This belongs to another department");
    }

    /** Any staff-side user of the department (HOD, tutor, subject staff) or the principal. */
    public void requireDepartmentMember(User u, String departmentId) {
        if (u.getRole() == Role.PRINCIPAL) return;
        if (u.getRole() != Role.STUDENT && sameDepartment(u, departmentId)) return;
        throw ApiException.forbidden("This belongs to another department");
    }

    public ClassRoom classOrThrow(String classId) {
        return classes.findById(classId).orElseThrow(() -> ApiException.notFound("Class not found"));
    }

    public boolean isTutorOf(User u, ClassRoom c) {
        return u.getRole() == Role.TUTOR && Objects.equals(c.getTutorUserId(), u.getId());
    }

    /** Principal, HOD of the department, or the class tutor. */
    public ClassRoom manageableClass(User u, String classId) {
        ClassRoom c = classOrThrow(classId);
        if (u.getRole() == Role.PRINCIPAL) return c;
        if (u.getRole() == Role.HOD && sameDepartment(u, c.getDepartmentId())) return c;
        if (isTutorOf(u, c)) return c;
        throw ApiException.forbidden("You do not manage this class");
    }

    /** HOD of the department or the principal only. */
    public ClassRoom hodClass(User u, String classId) {
        ClassRoom c = classOrThrow(classId);
        requireDepartmentAdmin(u, c.getDepartmentId());
        return c;
    }

    public boolean canView(User u, ClassRoom c) {
        switch (u.getRole()) {
            case PRINCIPAL: return true;
            case HOD: return sameDepartment(u, c.getDepartmentId());
            case TUTOR:
            case SUBJECT_STAFF:
                return isTutorOf(u, c)
                        || examinations.findByMarkEntryStaffId(u.getId()).stream().anyMatch(e -> e.getClassId().equals(c.getId()))
                        || subjectAssignments.existsByClassIdAndStaffUserId(c.getId(), u.getId())
                        || !permissions.findByStaffUserIdAndActiveTrue(u.getId()).stream()
                            .filter(p -> p.getClassId().equals(c.getId())).toList().isEmpty();
            case STUDENT:
                return students.findByUserId(u.getId()).map(s -> c.getId().equals(s.getClassId())).orElse(false);
            default: return false;
        }
    }

    public ClassRoom viewableClass(User u, String classId) {
        ClassRoom c = classOrThrow(classId);
        if (!canView(u, c)) throw ApiException.forbidden("You cannot access this class");
        return c;
    }

    public Student currentStudent(User u) {
        if (u.getRole() != Role.STUDENT) throw ApiException.forbidden("Students only");
        return students.findByUserId(u.getId()).orElseThrow(() -> ApiException.notFound("Student profile not found"));
    }

    /** Staff-side read access to a single student (class view rules + department isolation). */
    public Student viewableStudent(User u, String studentId) {
        Student s = students.findById(studentId).orElseThrow(() -> ApiException.notFound("Student not found"));
        if (u.getRole() == Role.STUDENT) {
            if (!s.getUserId().equals(u.getId())) throw ApiException.forbidden("You can only view your own record");
            return s;
        }
        viewableClass(u, s.getClassId());
        return s;
    }

    public Student manageableStudent(User u, String studentId) {
        Student s = students.findById(studentId).orElseThrow(() -> ApiException.notFound("Student not found"));
        manageableClass(u, s.getClassId());
        return s;
    }

    /** Period-level rule: HOD / class tutor always; other staff only with an active permission for that class+period. */
    public void requirePeriodAccess(User u, ClassRoom c, int period, LocalDate date) {
        if (period < 1 || period > 5) throw ApiException.badRequest("Period must be between 1 and 5");
        if (u.getRole() == Role.HOD && sameDepartment(u, c.getDepartmentId())) return;
        if (isTutorOf(u, c)) return;
        if (u.getRole() == Role.TUTOR || u.getRole() == Role.SUBJECT_STAFF) {
            boolean ok = permissions.findByClassIdAndStaffUserIdAndPeriodAndActiveTrue(c.getId(), u.getId(), period)
                    .stream().anyMatch(p -> p.getDate() == null || p.getDate().equals(date));
            if (ok) return;
        }
        throw ApiException.forbidden("You are not authorized for this class and period");
    }
}
