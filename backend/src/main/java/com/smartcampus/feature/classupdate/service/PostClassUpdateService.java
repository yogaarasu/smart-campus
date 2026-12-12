package com.smartcampus.feature.classupdate.service;

import com.smartcampus.common.*;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.classupdate.dto.ClassUpdateDto.PostRequest;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import com.smartcampus.websocket.StompAuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PostClassUpdateService {
    private static final Set<ClassUpdateType> TUTOR_ONLY = Set.of(ClassUpdateType.SUBSTITUTE_ASSIGNED);

    private final CurrentUser current;
    private final AccessGuard guard;
    private final Clock clock;
    private final TimetableRepository timetables;
    private final ClassUpdateRepository updates;
    private final AttendancePermissionRepository permissions;
    private final UserRepository users;
    private final NotificationService notifications;
    private final SimpMessagingTemplate ws;
    private final AuditService audit;

    /**
     * The timetable staff of that period, the tutor, or the HOD can post. Substitutes can only be assigned
     * by tutor/HOD, and the substitute automatically receives attendance permission for that period today.
     */
    public ClassUpdate post(PostRequest r) {
        User actor = current.get();
        ClassRoom c = guard.viewableClass(actor, r.classId());
        LocalDate today = clock.today();

        boolean owner = timetables.findByClassIdAndDayOfWeekAndPeriod(c.getId(), today.getDayOfWeek(), r.period())
                .map(t -> t.getStaffUserId().equals(actor.getId())).orElse(false);
        boolean admin = actor.getRole() == Role.HOD || guard.isTutorOf(actor, c);
        if (!owner && !admin) throw ApiException.forbidden("Only the staff of this period, the tutor or the HOD can post updates");
        if (TUTOR_ONLY.contains(r.type()) && !admin) throw ApiException.forbidden("Only the tutor or HOD can assign a substitute");

        ClassUpdate u = new ClassUpdate();
        u.setClassId(c.getId());
        u.setDate(today);
        u.setPeriod(r.period());
        u.setStaffUserId(actor.getId());
        u.setStaffName(actor.getFullName());
        u.setType(r.type());
        u.setMessage(r.message());

        if (r.type() == ClassUpdateType.SUBSTITUTE_ASSIGNED) {
            User sub = users.findById(r.substituteStaffUserId() == null ? "" : r.substituteStaffUserId())
                    .filter(x -> c.getDepartmentId().equals(x.getDepartmentId()) && (x.getRole() == Role.TUTOR || x.getRole() == Role.SUBJECT_STAFF))
                    .orElseThrow(() -> ApiException.badRequest("Choose a substitute from this department"));
            u.setMessage((r.message() == null ? "" : r.message() + " ") + "Substitute: " + sub.getFullName());
            AttendancePermission p = permissions.findByClassIdAndStaffUserIdAndPeriodAndDate(c.getId(), sub.getId(), r.period(), today)
                    .orElseGet(AttendancePermission::new);
            p.setClassId(c.getId());
            p.setStaffUserId(sub.getId());
            p.setPeriod(r.period());
            p.setDate(today);
            p.setGrantedBy(actor.getId());
            p.setActive(true);
            permissions.save(p);
            notifications.notify(sub.getId(), "Substitute duty", c.getDisplayName() + ", period " + r.period());
        }
        u = updates.save(u);

        if (!admin || r.type() == ClassUpdateType.NOT_COMING_TODAY || r.type() == ClassUpdateType.CLASS_CANCELLED)
            notifications.notify(c.getTutorUserId(), "Class update: " + r.type(), c.getDisplayName() + ", period " + r.period());

        ws.convertAndSend(StompAuthInterceptor.CLASS_TOPIC + c.getId(), u);
        audit.log(actor, "CLASS_UPDATE", "ClassUpdate", u.getId(), r.type().name());
        return u;
    }
}
