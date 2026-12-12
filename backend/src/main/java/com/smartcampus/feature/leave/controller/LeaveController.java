package com.smartcampus.feature.leave.controller;

import com.smartcampus.feature.leave.dto.LeaveDto.*;
import com.smartcampus.feature.leave.service.LeaveService;
import com.smartcampus.model.LeaveRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
public class LeaveController {
    private final LeaveService service;

    @PostMapping public LeaveRequest apply(@Valid @RequestBody Form f) { return service.apply(f); }
    @GetMapping public List<LeaveRequest> list() { return service.list(); }
    @PostMapping("/{id}/decision") public LeaveRequest decide(@PathVariable String id, @RequestBody Decision d) { return service.decide(id, d); }
}
