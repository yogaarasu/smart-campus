package com.smartcampus.common;

import com.smartcampus.model.AuditLog;
import com.smartcampus.model.User;
import com.smartcampus.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditService {
    private final AuditLogRepository repo;

    public void log(User actor, String action, String entity, String entityId, String detail) {
        AuditLog a = new AuditLog();
        a.setActorId(actor == null ? null : actor.getId());
        a.setActorName(actor == null ? "system" : actor.getFullName());
        a.setAction(action);
        a.setEntity(entity);
        a.setEntityId(entityId);
        a.setDetail(detail);
        repo.save(a);
    }
}
