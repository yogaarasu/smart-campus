package com.smartcampus.feature.announcement.service;

import com.smartcampus.feature.org.service.ListClassesService;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import com.smartcampus.repository.*;
import com.smartcampus.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ListAnnouncementsService {
    private final CurrentUser current;
    private final AnnouncementRepository announcements;
    private final ListClassesService myClasses;

    /** College-wide + my department + my classes. Principal sees everything. */
    public List<Announcement> visible() {
        User u = current.get();
        if (u.getRole() == Role.PRINCIPAL) return announcements.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
        List<Announcement> out = new ArrayList<>(announcements.findByScopeOrderByCreatedAtDesc(AnnouncementScope.COLLEGE));
        if (u.getDepartmentId() != null)
            out.addAll(announcements.findByScopeAndScopeIdInOrderByCreatedAtDesc(AnnouncementScope.DEPARTMENT, List.of(u.getDepartmentId())));
        List<String> classIds = myClasses.list(null).stream().map(ClassRoom::getId).toList();
        if (!classIds.isEmpty()) out.addAll(announcements.findByScopeAndScopeIdInOrderByCreatedAtDesc(AnnouncementScope.CLASS, classIds));
        out.sort(Comparator.comparing(Announcement::getCreatedAt).reversed());
        return out;
    }
}
