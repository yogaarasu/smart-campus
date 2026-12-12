package com.smartcampus.feature.exam.service;

import com.smartcampus.common.*;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Result lifecycle: DRAFT -> (staff) MARKS_SUBMITTED -> (tutor) REVIEWED -> (HOD) PUBLISHED. */
@Service
@RequiredArgsConstructor
public class ExamWorkflowService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final ExamAccess access;
    private final ExaminationRepository exams;
    private final MarkRepository marks;
    private final StudentRepository students;
    private final NotificationService notifications;
    private final AuditService audit;

    public Examination submit(String examId) {
        var u = current.get();
        Examination e = access.load(examId);
        if (!access.isMarkEntryStaff(u, e) && !access.isManager(u, e)) throw ApiException.forbidden("Not authorized");
        require(e, ExamStatus.DRAFT);
        long entered = marks.findByExamId(examId).size();
        if (entered < students.countByClassId(e.getClassId())) throw ApiException.badRequest("Enter marks for every student before submitting");
        return move(u, e, ExamStatus.MARKS_SUBMITTED);
    }

    public Examination review(String examId) {
        var u = current.get();
        Examination e = access.load(examId);
        ClassRoom c = guard.manageableClass(u, e.getClassId());
        if (u.getRole() == Role.PRINCIPAL) throw ApiException.forbidden("Tutor or HOD only");
        require(e, ExamStatus.MARKS_SUBMITTED);
        notifications.notify(c.getTutorUserId(), "Marks reviewed", e.getSubjectCode());
        return move(u, e, ExamStatus.REVIEWED);
    }

    public Examination publish(String examId) {
        var u = current.get();
        Examination e = access.load(examId);
        guard.requireRole(u, Role.HOD);
        guard.requireDepartmentAdmin(u, e.getDepartmentId());
        require(e, ExamStatus.REVIEWED);
        Examination saved = move(u, e, ExamStatus.PUBLISHED);
        students.findByClassId(e.getClassId()).forEach(s ->
                notifications.notify(s.getUserId(), "Result published", e.getSubjectCode() + " - " + e.getSubjectName()));
        return saved;
    }

    private void require(Examination e, ExamStatus expected) {
        if (e.getStatus() != expected) throw ApiException.conflict("Expected status " + expected + " but found " + e.getStatus());
    }

    private Examination move(User u, Examination e, ExamStatus to) {
        e.setStatus(to);
        audit.log(u, "EXAM_" + to, "Examination", e.getId(), e.getSubjectCode());
        return exams.save(e);
    }
}
