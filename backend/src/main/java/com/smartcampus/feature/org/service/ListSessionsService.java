package com.smartcampus.feature.org.service;

import com.smartcampus.model.AcademicSession;
import com.smartcampus.repository.AcademicSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListSessionsService {
    private final AcademicSessionRepository sessions;
    public List<AcademicSession> list() { return sessions.findAllByOrderByStartDateDesc(); }
}
