package com.smartcampus.feature.people.service;

import com.smartcampus.model.Student;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetStudentService {
    private final CurrentUser current;
    private final AccessGuard guard;

    public Student get(String id) { return guard.viewableStudent(current.get(), id); }

    public Student me() { return guard.currentStudent(current.get()); }
}
