package com.smartcampus.feature.exam.service;

import com.smartcampus.feature.exam.dto.ExamDto.*;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.ExamStatus;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ViewMyResultsService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final ExaminationRepository exams;
    private final MarkRepository marks;

    /** A student only ever receives their own marks, and only for PUBLISHED examinations. */
    public ResultSummary mine() {
        Student s = guard.currentStudent(current.get());
        List<ResultRow> rows = new ArrayList<>();
        long earned = 0, max = 0, arrears = 0;
        for (Examination e : exams.findByClassIdAndStatus(s.getClassId(), ExamStatus.PUBLISHED)) {
            Optional<Mark> m = marks.findByExamIdAndStudentId(e.getId(), s.getId());
            if (m.isEmpty()) continue;
            int total = m.get().getInternal() + m.get().getExternal();
            boolean passed = total >= e.getPassMark();
            double pct = Math.round(total * 10000.0 / e.getTotalMax()) / 100.0;
            rows.add(new ResultRow(e.getId(), e.getSemester(), e.getSubjectCode(), e.getSubjectName(), m.get().getInternal(),
                    m.get().getExternal(), total, e.getInternalMax(), e.getExternalMax(), e.getTotalMax(), pct,
                    GradeCalculator.grade(pct, passed), passed));
            earned += total;
            max += e.getTotalMax();
            if (!passed) arrears++;
        }
        rows.sort(Comparator.comparingInt(ResultRow::semester).thenComparing(ResultRow::subjectCode));
        return new ResultSummary(rows, arrears, max == 0 ? 0 : Math.round(earned * 10000.0 / max) / 100.0);
    }
}
