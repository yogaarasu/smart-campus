package com.smartcampus.feature.org.service;

import com.smartcampus.common.exception.ApiException;
import com.smartcampus.model.ClassRoom;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ListClassesService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final ClassRoomRepository classes;
    private final SubjectAssignmentRepository assignments;
    private final AttendancePermissionRepository permissions;
    private final StudentRepository students;

    /** Returns only classes the signed-in user is allowed to see. */
    public List<ClassRoom> list(String departmentId) {
        var u = current.get();
        switch (u.getRole()) {
            case PRINCIPAL:
                if (departmentId == null) throw ApiException.badRequest("departmentId is required");
                return classes.findByDepartmentId(departmentId);
            case HOD:
                return classes.findByDepartmentId(u.getDepartmentId());
            case TUTOR:
            case SUBJECT_STAFF: {
                Set<String> ids = new LinkedHashSet<>();
                classes.findByTutorUserId(u.getId()).forEach(c -> ids.add(c.getId()));
                assignments.findByStaffUserId(u.getId()).forEach(a -> ids.add(a.getClassId()));
                permissions.findByStaffUserIdAndActiveTrue(u.getId()).forEach(p -> ids.add(p.getClassId()));
                return ids.isEmpty() ? List.of() : classes.findAllById(ids);
            }
            default:
                return students.findByUserId(u.getId()).flatMap(s -> classes.findById(s.getClassId())).map(List::of).orElse(List.of());
        }
    }
}
