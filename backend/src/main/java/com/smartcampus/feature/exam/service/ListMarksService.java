package com.smartcampus.feature.exam.service;

import com.smartcampus.model.Mark;
import com.smartcampus.repository.MarkRepository;
import com.smartcampus.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListMarksService {
    private final CurrentUser current;
    private final ExamAccess access;
    private final MarkRepository marks;

    public List<Mark> forExam(String examId) {
        var e = access.load(examId);
        access.requireManagerOrEntryStaff(current.get(), e);
        return marks.findByExamId(examId);
    }
}
