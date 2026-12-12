package com.smartcampus.feature.exam.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.exam.dto.ExamDto.ExamRequest;
import com.smartcampus.model.*;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateExamService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final ExaminationRepository exams;
    private final UserRepository users;
    private final AuditService audit;

    public Examination create(ExamRequest r) {
        var actor = current.get();
        ClassRoom c = guard.manageableClass(actor, r.classId());
        int total = r.internalMax() + r.externalMax();
        if (total <= 0 || r.passMark() > total) throw ApiException.badRequest("Pass mark must not exceed total maximum marks");
        User staff = users.findById(r.markEntryStaffId()).filter(x -> c.getDepartmentId().equals(x.getDepartmentId()))
                .orElseThrow(() -> ApiException.badRequest("Choose a staff member from this department"));
        Examination e = new Examination();
        e.setClassId(c.getId());
        e.setDepartmentId(c.getDepartmentId());
        e.setSemester(r.semester());
        e.setSubjectCode(r.subjectCode().trim().toUpperCase());
        e.setSubjectName(r.subjectName().trim());
        e.setInternalMax(r.internalMax());
        e.setExternalMax(r.externalMax());
        e.setTotalMax(total);
        e.setPassMark(r.passMark());
        e.setMarkEntryStaffId(staff.getId());
        e.setCreatedBy(actor.getId());
        e = exams.save(e);
        audit.log(actor, "CREATE", "Examination", e.getId(), e.getSubjectCode());
        return e;
    }
}
