package com.smartcampus.feature.org.service;

import com.smartcampus.common.*;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.org.dto.OrgDto.HodRequest;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AssignHodService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final DepartmentRepository departments;
    private final StaffProfileRepository staff;
    private final UserRepository users;
    private final UserFactory userFactory;
    private final AuditService audit;

    public Department assign(String departmentId, HodRequest r) {
        var actor = current.get();
        guard.requireRole(actor, Role.PRINCIPAL);
        Department d = departments.findById(departmentId).orElseThrow(() -> ApiException.notFound("Department not found"));
        if (d.getHodUserId() != null) throw ApiException.conflict("This department already has an HOD");

        User hod = userFactory.create(r.username(), r.fullName(), r.email(), r.password(), Role.HOD, d.getId());
        StaffProfile p = new StaffProfile();
        p.setUserId(hod.getId());
        p.setEmployeeId(r.employeeId());
        p.setDepartmentId(d.getId());
        p.setName(r.fullName());
        p.setDesignation("Head of Department");
        p.setRole(Role.HOD);
        p = staff.save(p);
        hod.setProfileId(p.getId());
        users.save(hod);

        d.setHodUserId(hod.getId());
        d = departments.save(d);
        audit.log(actor, "ASSIGN_HOD", "Department", d.getId(), hod.getUsername());
        return d;
    }
}
