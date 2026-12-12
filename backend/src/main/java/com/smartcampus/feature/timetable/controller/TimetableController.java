package com.smartcampus.feature.timetable.controller;

import com.smartcampus.feature.timetable.dto.TimetableDto.*;
import com.smartcampus.feature.timetable.service.*;
import com.smartcampus.model.Timetable;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/timetables")
@RequiredArgsConstructor
public class TimetableController {
    private final SaveTimetableEntryService save;
    private final DeleteTimetableEntryService delete;
    private final ViewTimetableService view;

    @PutMapping("/entries") public Timetable save(@Valid @RequestBody EntryRequest r) { return save.save(r); }
    @DeleteMapping("/entries/{id}") public void delete(@PathVariable String id) { delete.delete(id); }
    @GetMapping("/class/{classId}") public List<Timetable> week(@PathVariable String classId) { return view.week(classId); }
    @GetMapping("/class/{classId}/now") public NowNext now(@PathVariable String classId) { return view.nowNext(classId); }
    @GetMapping("/me") public List<Timetable> mine() { return view.mine(); }
}
