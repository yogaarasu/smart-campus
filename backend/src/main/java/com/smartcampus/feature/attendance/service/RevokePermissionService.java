package com.smartcampus.feature.attendance.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.model.AttendancePermission;
import com.smartcampus.repository.AttendancePermissionRepository;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RevokePermissionService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final AttendancePermissionRepository permissions;
    private final AuditService audit;

    public void revoke(String id) {
        var actor = current.get();
        AttendancePermission p = permissions.findById(id).orElseThrow(() -> ApiException.notFound("Permission not found"));
        guard.manageableClass(actor, p.getClassId());
        p.setActive(false);
        permissions.save(p);
        audit.log(actor, "REVOKE_ATTENDANCE", "AttendancePermission", id, null);
    }
}
