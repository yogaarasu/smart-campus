package com.smartcampus.feature.org.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.feature.org.dto.OrgDto.ProgrammeRequest;
import com.smartcampus.model.Programme;
import com.smartcampus.repository.ProgrammeRepository;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateProgrammeService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final ProgrammeRepository programmes;
    private final AuditService audit;

    public Programme create(ProgrammeRequest r) {
        var u = current.get();
        guard.requireDepartmentAdmin(u, r.departmentId());
        Programme p = new Programme();
        p.setDepartmentId(r.departmentId());
        p.setType(r.type());
        p.setName(r.name().trim());
        p = programmes.save(p);
        audit.log(u, "CREATE", "Programme", p.getId(), p.getName());
        return p;
    }
}
