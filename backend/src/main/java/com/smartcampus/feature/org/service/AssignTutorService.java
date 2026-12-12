package com.smartcampus.feature.org.service;

import com.smartcampus.common.*;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AssignTutorService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final UserRepository users;
    private final ClassRoomRepository classes;
    private final TutorAssignmentRepository tutorAssignments;
    private final NotificationService notifications;
    private final AuditService audit;

    public ClassRoom assign(String classId, String tutorUserId) {
        var u = current.get();
        ClassRoom c = guard.hodClass(u, classId);
        User tutor = users.findById(tutorUserId).orElseThrow(() -> ApiException.notFound("Staff not found"));
        if (tutor.getRole() != Role.TUTOR || !c.getDepartmentId().equals(tutor.getDepartmentId()))
            throw ApiException.badRequest("Choose a tutor account from the same department");

        TutorAssignment ta = tutorAssignments.findByClassId(classId).orElseGet(TutorAssignment::new);
        ta.setClassId(classId);
        ta.setTutorUserId(tutorUserId);
        tutorAssignments.save(ta);
        c.setTutorUserId(tutorUserId);
        c = classes.save(c);

        notifications.notify(tutorUserId, "You are now class tutor", c.getDisplayName());
        audit.log(u, "ASSIGN_TUTOR", "ClassRoom", classId, tutor.getUsername());
        return c;
    }
}
