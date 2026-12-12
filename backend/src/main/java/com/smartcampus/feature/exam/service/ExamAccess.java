package com.smartcampus.feature.exam.service;

import com.smartcampus.common.exception.ApiException;
import com.smartcampus.model.*;
import com.smartcampus.repository.ExaminationRepository;
import com.smartcampus.security.AccessGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Exam-level authorization shared by the exam services. */
@Component
@RequiredArgsConstructor
public class ExamAccess {
    private final ExaminationRepository exams;
    private final AccessGuard guard;

    public Examination load(String id) {
        return exams.findById(id).orElseThrow(() -> ApiException.notFound("Examination not found"));
    }

    public boolean isManager(User u, Examination e) {
        try { guard.manageableClass(u, e.getClassId()); return true; } catch (ApiException ex) { return false; }
    }

    public boolean isMarkEntryStaff(User u, Examination e) { return u.getId().equals(e.getMarkEntryStaffId()); }

    public void requireManagerOrEntryStaff(User u, Examination e) {
        if (!isManager(u, e) && !isMarkEntryStaff(u, e)) throw ApiException.forbidden("You are not authorized for this examination");
    }
}
