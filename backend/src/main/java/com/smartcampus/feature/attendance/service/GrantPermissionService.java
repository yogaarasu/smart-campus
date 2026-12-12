package com.smartcampus.feature.attendance.service;

import com.smartcampus.common.*;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.attendance.dto.AttendanceDto.GrantRequest;
import com.smartcampus.model.*;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GrantPermissionService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final AttendancePermissionRepository permissions;
    private final SubjectAssignmentRepository assignments;
    private final NotificationService notifications;
    private final AuditService audit;

    /** Tutor/HOD grants a staff member the right to mark one period of one class (optionally for one date only). */
    public AttendancePermission grant(GrantRequest r) {
        var actor = current.get();
        ClassRoom c = guard.manageableClass(actor, r.classId());
        if (!assignments.existsByClassIdAndStaffUserId(c.getId(), r.staffUserId()))
            throw ApiException.badRequest("This staff member is not assigned to the class");
        AttendancePermission p = permissions.findByClassIdAndStaffUserIdAndPeriodAndDate(c.getId(), r.staffUserId(), r.period(), r.date())
                .orElseGet(AttendancePermission::new);
        p.setClassId(c.getId());
        p.setStaffUserId(r.staffUserId());
        p.setPeriod(r.period());
        p.setDate(r.date());
        p.setGrantedBy(actor.getId());
        p.setActive(true);
        p = permissions.save(p);
        notifications.notify(r.staffUserId(), "Attendance permission", c.getDisplayName() + ", period " + r.period());
        audit.log(actor, "GRANT_ATTENDANCE", "AttendancePermission", p.getId(), "P" + r.period());
        return p;
    }
}
