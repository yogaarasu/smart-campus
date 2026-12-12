package com.smartcampus.feature.classupdate.controller;

import com.smartcampus.feature.classupdate.dto.ClassUpdateDto.PostRequest;
import com.smartcampus.feature.classupdate.service.*;
import com.smartcampus.model.ClassUpdate;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/class-updates")
@RequiredArgsConstructor
public class ClassUpdateController {
    private final PostClassUpdateService post;
    private final ListClassUpdatesService list;

    @PostMapping public ClassUpdate post(@Valid @RequestBody PostRequest r) { return post.post(r); }
    @GetMapping("/class/{classId}/today") public List<ClassUpdate> today(@PathVariable String classId) { return list.today(classId); }
}
