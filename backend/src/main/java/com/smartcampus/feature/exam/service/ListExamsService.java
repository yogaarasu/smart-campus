package com.smartcampus.feature.exam.service;

import com.smartcampus.model.Examination;
import com.smartcampus.repository.ExaminationRepository;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListExamsService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final ExaminationRepository exams;

    /** Managers see every exam of the class; other staff see only exams assigned to them for mark entry. */
    public List<Examination> forClass(String classId) {
        var u = current.get();
        try {
            guard.manageableClass(u, classId);
            return exams.findByClassId(classId);
        } catch (RuntimeException e) {
            guard.viewableClass(u, classId);
            return exams.findByClassId(classId).stream().filter(x -> u.getId().equals(x.getMarkEntryStaffId())).toList();
        }
    }

    public List<Examination> assignedToMe() { return exams.findByMarkEntryStaffId(current.get().getId()); }
}
