package com.smartcampus.feature.org.service;

import com.smartcampus.model.Programme;
import com.smartcampus.repository.ProgrammeRepository;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListProgrammesService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final ProgrammeRepository programmes;

    public List<Programme> list(String departmentId) {
        guard.requireDepartmentMember(current.get(), departmentId);
        return programmes.findByDepartmentId(departmentId);
    }
}
