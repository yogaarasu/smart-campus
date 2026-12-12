package com.smartcampus.feature.timetable.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.model.Timetable;
import com.smartcampus.repository.TimetableRepository;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeleteTimetableEntryService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final TimetableRepository timetables;
    private final AuditService audit;

    public void delete(String id) {
        var actor = current.get();
        Timetable t = timetables.findById(id).orElseThrow(() -> ApiException.notFound("Timetable entry not found"));
        guard.manageableClass(actor, t.getClassId());
        timetables.delete(t);
        audit.log(actor, "DELETE_TIMETABLE", "Timetable", id, null);
    }
}
