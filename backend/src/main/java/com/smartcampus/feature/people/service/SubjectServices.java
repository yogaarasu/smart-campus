package com.smartcampus.feature.people.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.people.dto.PeopleDto.*;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/** Subject master data and subject-to-staff assignment (kept together: they share the same collaborators). */
@Service
@RequiredArgsConstructor
public class SubjectServices {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final SubjectRepository subjects;
    private final SubjectAssignmentRepository assignments;
    private final UserRepository users;
    private final AuditService audit;

    public Subject create(SubjectRequest r) {
        var u = current.get();
        guard.requireDepartmentAdmin(u, r.departmentId());
        Subject s = new Subject();
        s.setDepartmentId(r.departmentId());
        s.setCode(r.code().trim().toUpperCase());
        s.setName(r.name().trim());
        s = subjects.save(s);
        audit.log(u, "CREATE", "Subject", s.getId(), s.getCode());
        return s;
    }

    public List<Subject> list(String departmentId) {
        guard.requireDepartmentMember(current.get(), departmentId);
        return subjects.findByDepartmentId(departmentId);
    }

    public SubjectAssignment assign(SubjectAssignRequest r) {
        var u = current.get();
        ClassRoom c = guard.manageableClass(u, r.classId());
        Subject s = subjects.findById(r.subjectId()).orElseThrow(() -> ApiException.notFound("Subject not found"));
        User staff = users.findById(r.staffUserId()).orElseThrow(() -> ApiException.notFound("Staff not found"));
        boolean teacher = staff.getRole() == Role.TUTOR || staff.getRole() == Role.SUBJECT_STAFF;
        if (!s.getDepartmentId().equals(c.getDepartmentId()) || !teacher || !c.getDepartmentId().equals(staff.getDepartmentId()))
            throw ApiException.badRequest("Subject and staff must belong to the class department");
        SubjectAssignment a = new SubjectAssignment();
        a.setClassId(c.getId());
        a.setSubjectId(s.getId());
        a.setStaffUserId(staff.getId());
        a = assignments.save(a);
        audit.log(u, "ASSIGN_SUBJECT", "SubjectAssignment", a.getId(), s.getCode() + " -> " + staff.getUsername());
        return a;
    }

    public List<SubjectAssignment> listAssignments(String classId) {
        guard.viewableClass(current.get(), classId);
        return assignments.findByClassId(classId);
    }
}
