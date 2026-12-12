package com.smartcampus.feature.announcement.service;

import com.smartcampus.common.*;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.announcement.dto.AnnouncementDto.CreateRequest;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CreateAnnouncementService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final AnnouncementRepository announcements;
    private final StudentRepository students;
    private final UserRepository users;
    private final NotificationService notifications;
    private final AuditService audit;

    public Announcement create(CreateRequest r) {
        User u = current.get();
        Announcement a = new Announcement();
        switch (r.scope()) {
            case COLLEGE -> guard.requireRole(u, Role.PRINCIPAL);
            case DEPARTMENT -> {
                if (r.scopeId() == null) throw ApiException.badRequest("Choose a department");
                guard.requireDepartmentAdmin(u, r.scopeId());
                a.setScopeId(r.scopeId());
            }
            case CLASS -> {
                if (r.scopeId() == null) throw ApiException.badRequest("Choose a class");
                guard.manageableClass(u, r.scopeId());
                a.setScopeId(r.scopeId());
            }
        }
        a.setScope(r.scope());
        a.setTitle(r.title().trim());
        a.setBody(r.body().trim());
        a.setCreatedBy(u.getId());
        a.setCreatedByName(u.getFullName());
        final Announcement saved = announcements.save(a);

        if (r.scope() == com.smartcampus.model.enums.AnnouncementScope.CLASS)
            students.findByClassId(r.scopeId()).forEach(s -> notifications.notify(s.getUserId(), saved.getTitle(), "New class announcement"));
        else if (r.scope() == com.smartcampus.model.enums.AnnouncementScope.DEPARTMENT)
            users.findByDepartmentIdAndRoleIn(r.scopeId(), List.of(Role.HOD, Role.TUTOR, Role.SUBJECT_STAFF))
                    .forEach(x -> notifications.notify(x.getId(), saved.getTitle(), "New department announcement"));
        audit.log(u, "ANNOUNCE", "Announcement", saved.getId(), saved.getScope().name());
        return saved;
    }
}
