package com.smartcampus.feature.people.service;

import com.smartcampus.common.*;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.people.dto.PeopleDto.StaffRequest;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateStaffService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final UserFactory userFactory;
    private final UserRepository users;
    private final StaffProfileRepository staff;
    private final AuditService audit;

    public StaffProfile create(StaffRequest r) {
        var actor = current.get();
        guard.requireDepartmentAdmin(actor, r.departmentId());
        if (actor.getRole() == Role.HOD && r.role() != Role.TUTOR && r.role() != Role.SUBJECT_STAFF)
            throw ApiException.badRequest("Role must be TUTOR or SUBJECT_STAFF");
        if (r.role() == Role.PRINCIPAL || r.role() == Role.STUDENT || r.role() == Role.HOD)
            throw ApiException.badRequest("Role must be TUTOR or SUBJECT_STAFF");

        User u = userFactory.create(r.username(), r.fullName(), r.email(), r.password(), r.role(), r.departmentId());
        StaffProfile p = new StaffProfile();
        p.setUserId(u.getId());
        p.setDepartmentId(r.departmentId());
        p.setEmployeeId(r.employeeId());
        p.setName(r.fullName());
        p.setDesignation(r.designation());
        p.setPhone(r.phone());
        p.setQualification(r.qualification());
        p.setRole(r.role());
        p = staff.save(p);
        u.setProfileId(p.getId());
        users.save(u);
        audit.log(actor, "CREATE", "StaffProfile", p.getId(), u.getUsername());
        return p;
    }
}
