package com.smartcampus.feature.org.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.org.dto.OrgDto.SessionRequest;
import com.smartcampus.model.AcademicSession;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.AcademicSessionRepository;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateSessionService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final AcademicSessionRepository sessions;
    private final AuditService audit;

    public AcademicSession create(SessionRequest r) {
        var u = current.get();
        guard.requireRole(u, Role.PRINCIPAL, Role.HOD);
        if (!r.endDate().isAfter(r.startDate())) throw ApiException.badRequest("End date must be after start date");
        AcademicSession s = new AcademicSession();
        s.setName(r.name().trim());
        s.setStartDate(r.startDate());
        s.setEndDate(r.endDate());
        s = sessions.save(s);
        audit.log(u, "CREATE", "AcademicSession", s.getId(), s.getName());
        return s;
    }
}
