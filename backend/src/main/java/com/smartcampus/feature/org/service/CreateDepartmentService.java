package com.smartcampus.feature.org.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.org.dto.OrgDto.DepartmentRequest;
import com.smartcampus.model.Department;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.DepartmentRepository;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateDepartmentService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final DepartmentRepository departments;
    private final AuditService audit;

    public Department create(DepartmentRequest r) {
        var u = current.get();
        guard.requireRole(u, Role.PRINCIPAL);
        String code = r.code().toUpperCase();
        if (departments.existsByCode(code)) throw ApiException.conflict("Department code already exists");
        Department d = new Department();
        d.setName(r.name().trim());
        d.setCode(code);
        d = departments.save(d);
        audit.log(u, "CREATE", "Department", d.getId(), d.getName());
        return d;
    }
}
