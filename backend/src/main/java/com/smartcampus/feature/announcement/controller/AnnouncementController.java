package com.smartcampus.feature.announcement.controller;

import com.smartcampus.feature.announcement.dto.AnnouncementDto.CreateRequest;
import com.smartcampus.feature.announcement.service.*;
import com.smartcampus.model.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AnnouncementController {
    private final CreateAnnouncementService create;
    private final ListAnnouncementsService list;
    private final NotificationQueryService notifications;

    @PostMapping("/announcements") public Announcement create(@Valid @RequestBody CreateRequest r) { return create.create(r); }
    @GetMapping("/announcements") public List<Announcement> list() { return list.visible(); }
    @GetMapping("/notifications") public Page<Notification> notifications(@RequestParam(defaultValue = "0") int page) { return notifications.list(page); }
    @GetMapping("/notifications/unread-count") public Map<String, Long> unread() { return notifications.unread(); }
    @PostMapping("/notifications/{id}/read") public void read(@PathVariable String id) { notifications.markRead(id); }
}
