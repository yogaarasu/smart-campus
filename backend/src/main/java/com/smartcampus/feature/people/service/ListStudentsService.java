package com.smartcampus.feature.people.service;

import com.smartcampus.common.exception.ApiException;
import com.smartcampus.model.Student;
import com.smartcampus.repository.StudentRepository;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ListStudentsService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final StudentRepository students;

    public Page<Student> list(String classId, String departmentId, String q, int page, int size) {
        var u = current.get();
        Pageable p = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100), Sort.by("registrationNumber"));
        String term = q == null ? "" : q.trim();
        if (classId != null) {
            guard.viewableClass(u, classId);
            return term.isEmpty() ? students.findByClassId(classId, p) : students.findByClassIdAndNameContainingIgnoreCase(classId, term, p);
        }
        if (departmentId != null) {
            guard.requireDepartmentAdmin(u, departmentId);
            return term.isEmpty() ? students.findByDepartmentId(departmentId, p)
                    : students.findByDepartmentIdAndNameContainingIgnoreCase(departmentId, term, p);
        }
        throw ApiException.badRequest("classId or departmentId is required");
    }
}
