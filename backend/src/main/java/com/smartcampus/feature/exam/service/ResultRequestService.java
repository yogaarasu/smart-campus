package com.smartcampus.feature.exam.service;

import com.smartcampus.common.*;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.exam.dto.ExamDto.*;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.RequestStatus;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/** Discrepancy / self-submitted marks are verification requests only; they never change official marks. */
@Service
@RequiredArgsConstructor
public class ResultRequestService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final ExamAccess access;
    private final ResultRequestRepository requests;
    private final ExaminationRepository exams;
    private final ClassRoomRepository classes;
    private final NotificationService notifications;
    private final AuditService audit;

    public ResultRequest create(DiscrepancyRequest r) {
        Student s = guard.currentStudent(current.get());
        Examination e = access.load(r.examId());
        if (!e.getClassId().equals(s.getClassId())) throw ApiException.forbidden("Not your examination");
        ResultRequest q = new ResultRequest();
        q.setStudentId(s.getId());
        q.setExamId(e.getId());
        q.setMessage(r.message());
        q.setClaimedInternal(r.claimedInternal());
        q.setClaimedExternal(r.claimedExternal());
        q = requests.save(q);
        classes.findById(s.getClassId()).ifPresent(c -> notifications.notify(c.getTutorUserId(), "Result query", s.getName() + " - " + e.getSubjectCode()));
        return q;
    }

    public List<ResultRequest> mine() { return requests.findByStudentId(guard.currentStudent(current.get()).getId()); }

    public List<ResultRequest> forExam(String examId) {
        Examination e = access.load(examId);
        guard.manageableClass(current.get(), e.getClassId());
        return requests.findByExamId(examId);
    }

    public ResultRequest review(String id, ReviewRequest r) {
        var u = current.get();
        ResultRequest q = requests.findById(id).orElseThrow(() -> ApiException.notFound("Request not found"));
        guard.manageableClass(u, access.load(q.getExamId()).getClassId());
        q.setStatus(r.status());
        q.setReviewNote(r.note());
        q = requests.save(q);
        audit.log(u, "REVIEW_RESULT_REQUEST", "ResultRequest", id, r.status().name());
        return q;
    }
}
