package com.smartcampus.feature.org.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.org.dto.OrgDto.ClassRequest;
import com.smartcampus.model.*;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateClassService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final ProgrammeRepository programmes;
    private final AcademicSessionRepository sessions;
    private final ClassRoomRepository classes;
    private final AuditService audit;

    public ClassRoom create(ClassRequest r) {
        var u = current.get();
        Programme p = programmes.findById(r.programmeId()).orElseThrow(() -> ApiException.notFound("Programme not found"));
        guard.requireDepartmentAdmin(u, p.getDepartmentId());
        AcademicSession s = sessions.findById(r.sessionId()).orElseThrow(() -> ApiException.notFound("Session not found"));

        ClassRoom c = new ClassRoom();
        c.setDepartmentId(p.getDepartmentId());
        c.setProgrammeId(p.getId());
        c.setSessionId(s.getId());
        c.setStudyYear(r.studyYear());
        c.setShift(r.shift());
        c.setSection(r.section().trim().toUpperCase());
        c.setDisplayName("%s %s - Year %d - %s - Sec %s".formatted(p.getType(), p.getName(), r.studyYear(), r.shift(), c.getSection()));
        c = classes.save(c);
        audit.log(u, "CREATE", "ClassRoom", c.getId(), c.getDisplayName());
        return c;
    }
}
