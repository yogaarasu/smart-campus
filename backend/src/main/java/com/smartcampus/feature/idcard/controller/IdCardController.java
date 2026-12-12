package com.smartcampus.feature.idcard.controller;

import com.smartcampus.feature.idcard.service.*;
import com.smartcampus.model.IdCard;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class IdCardController {
    private final IdCardService service;
    private final VerifyService verify;

    @PostMapping("/id-cards/student/{id}") public IdCard issue(@PathVariable String id) { return service.issue(id); }

    /** {id} may be a student id or the word "me". */
    @GetMapping("/id-cards/student/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable String id) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=id-card.pdf").body(service.pdf(id));
    }

    @GetMapping("/public/verify/id/{token}") public Map<String, Object> verifyId(@PathVariable String token) { return verify.idCard(token); }
    @GetMapping("/public/verify/pass/{token}") public Map<String, Object> verifyPass(@PathVariable String token) { return verify.busPass(token); }
}
