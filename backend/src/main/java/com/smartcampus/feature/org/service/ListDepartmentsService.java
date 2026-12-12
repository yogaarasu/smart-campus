package com.smartcampus.feature.org.service;

import com.smartcampus.model.Department;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.DepartmentRepository;
import com.smartcampus.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListDepartmentsService {
    private final CurrentUser current;
    private final DepartmentRepository departments;

    /** Principal sees all; everyone else sees only their own department. */
    public List<Department> list() {
        var u = current.get();
        if (u.getRole() == Role.PRINCIPAL) return departments.findAll();
        return u.getDepartmentId() == null ? List.of() : departments.findById(u.getDepartmentId()).map(List::of).orElse(List.of());
    }
}
