package com.smartcampus.common;

import com.smartcampus.model.Notification;
import com.smartcampus.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository repo;

    public void notify(String userId, String title, String body) {
        if (userId == null) return;
        Notification n = new Notification();
        n.setUserId(userId);
        n.setTitle(title);
        n.setBody(body);
        repo.save(n);
    }

    public void notifyMany(Collection<String> userIds, String title, String body) {
        userIds.forEach(id -> notify(id, title, body));
    }
}
