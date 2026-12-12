package com.smartcampus.feature.classupdate.service;

import com.smartcampus.common.Clock;
import com.smartcampus.model.ClassUpdate;
import com.smartcampus.repository.ClassUpdateRepository;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListClassUpdatesService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final ClassUpdateRepository updates;
    private final Clock clock;

    public List<ClassUpdate> today(String classId) {
        guard.viewableClass(current.get(), classId);
        return updates.findByClassIdAndDateOrderByCreatedAtAsc(classId, clock.today());
    }
}
