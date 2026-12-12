package com.smartcampus.feature.announcement.service;

import com.smartcampus.common.exception.ApiException;
import com.smartcampus.model.Notification;
import com.smartcampus.repository.NotificationRepository;
import com.smartcampus.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationQueryService {
    private final CurrentUser current;
    private final NotificationRepository repo;

    public Page<Notification> list(int page) {
        return repo.findByUserIdOrderByCreatedAtDesc(current.get().getId(), PageRequest.of(Math.max(page, 0), 20));
    }

    public Map<String, Long> unread() { return Map.of("unread", repo.countByUserIdAndReadFalse(current.get().getId())); }

    public void markRead(String id) {
        Notification n = repo.findById(id).orElseThrow(() -> ApiException.notFound("Notification not found"));
        if (!n.getUserId().equals(current.get().getId())) throw ApiException.forbidden("Not your notification");
        n.setRead(true);
        repo.save(n);
    }
}
