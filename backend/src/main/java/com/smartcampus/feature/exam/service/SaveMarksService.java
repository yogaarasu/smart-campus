package com.smartcampus.feature.exam.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.exam.dto.ExamDto.*;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.ExamStatus;
import com.smartcampus.repository.*;
import com.smartcampus.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SaveMarksService {
    private final CurrentUser current;
    private final ExamAccess access;
    private final MarkRepository marks;
    private final StudentRepository students;
    private final AuditService audit;

    public int save(String examId, SaveMarksRequest r) {
        var actor = current.get();
        Examination e = access.load(examId);
        access.requireManagerOrEntryStaff(actor, e);
        boolean manager = access.isManager(actor, e);
        boolean editable = e.getStatus() == ExamStatus.DRAFT || (manager && e.getStatus() == ExamStatus.MARKS_SUBMITTED);
        if (!editable) throw ApiException.conflict("Marks are locked at status " + e.getStatus());

        Set<String> roster = students.findByClassId(e.getClassId()).stream().map(Student::getId).collect(Collectors.toSet());
        for (MarkEntry m : r.marks()) {
            if (!roster.contains(m.studentId())) throw ApiException.badRequest("Student does not belong to this class");
            if (m.internal() > e.getInternalMax() || m.external() > e.getExternalMax())
                throw ApiException.badRequest("Marks exceed the maximum for " + e.getSubjectCode());
            Mark mark = marks.findByExamIdAndStudentId(examId, m.studentId()).orElseGet(Mark::new);
            mark.setExamId(examId);
            mark.setStudentId(m.studentId());
            mark.setInternal(m.internal());
            mark.setExternal(m.external());
            mark.setEnteredBy(actor.getId());
            mark.setUpdatedAt(Instant.now());
            marks.save(mark);
        }
        audit.log(actor, "SAVE_MARKS", "Examination", examId, r.marks().size() + " rows");
        return r.marks().size();
    }
}
