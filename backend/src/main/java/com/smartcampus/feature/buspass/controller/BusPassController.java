package com.smartcampus.feature.buspass.controller;

import com.smartcampus.feature.buspass.dto.BusPassDto.*;
import com.smartcampus.feature.buspass.service.BusPassService;
import com.smartcampus.model.BusPass;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bus-passes")
@RequiredArgsConstructor
public class BusPassController {
    private final BusPassService service;

    @PostMapping public BusPass request(@Valid @RequestBody RequestForm r) { return service.request(r); }
    @GetMapping public List<BusPass> list() { return service.list(); }
    @PostMapping("/{id}/decision") public BusPass decide(@PathVariable String id, @RequestBody Decision d) { return service.decide(id, d); }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable String id) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=bus-pass.pdf").body(service.pdf(id));
    }
}
