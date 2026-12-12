package com.smartcampus.feature.attendance.service;

import com.smartcampus.model.AttendancePermission;
import com.smartcampus.repository.AttendancePermissionRepository;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListPermissionsService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final AttendancePermissionRepository permissions;

    public List<AttendancePermission> forClass(String classId) {
        guard.manageableClass(current.get(), classId);
        return permissions.findByClassId(classId);
    }

    public List<AttendancePermission> mine() {
        return permissions.findByStaffUserIdAndActiveTrue(current.get().getId());
    }
}
