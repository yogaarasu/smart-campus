package com.smartcampus.feature.exam.controller;

import com.smartcampus.feature.exam.dto.ExamDto.*;
import com.smartcampus.feature.exam.service.*;
import com.smartcampus.model.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ExamController {
    private final CreateExamService create;
    private final ListExamsService list;
    private final SaveMarksService saveMarks;
    private final ListMarksService listMarks;
    private final ExamWorkflowService workflow;
    private final ViewMyResultsService myResults;
    private final ResultRequestService requests;

    @PostMapping("/exams") public Examination create(@Valid @RequestBody ExamRequest r) { return create.create(r); }
    @GetMapping("/exams") public List<Examination> byClass(@RequestParam String classId) { return list.forClass(classId); }
    @GetMapping("/exams/assigned-to-me") public List<Examination> mine() { return list.assignedToMe(); }
    @GetMapping("/exams/{id}/marks") public List<Mark> marks(@PathVariable String id) { return listMarks.forExam(id); }
    @PutMapping("/exams/{id}/marks") public Map<String, Integer> save(@PathVariable String id, @Valid @RequestBody SaveMarksRequest r) { return Map.of("saved", saveMarks.save(id, r)); }
    @PostMapping("/exams/{id}/submit") public Examination submit(@PathVariable String id) { return workflow.submit(id); }
    @PostMapping("/exams/{id}/review") public Examination review(@PathVariable String id) { return workflow.review(id); }
    @PostMapping("/exams/{id}/publish") public Examination publish(@PathVariable String id) { return workflow.publish(id); }

    @GetMapping("/results/me") public ResultSummary results() { return myResults.mine(); }
    @PostMapping("/results/requests") public ResultRequest request(@Valid @RequestBody DiscrepancyRequest r) { return requests.create(r); }
    @GetMapping("/results/requests/me") public List<ResultRequest> myRequests() { return requests.mine(); }
    @GetMapping("/exams/{id}/requests") public List<ResultRequest> examRequests(@PathVariable String id) { return requests.forExam(id); }
    @PutMapping("/results/requests/{id}") public ResultRequest review(@PathVariable String id, @Valid @RequestBody ReviewRequest r) { return requests.review(id, r); }
}
