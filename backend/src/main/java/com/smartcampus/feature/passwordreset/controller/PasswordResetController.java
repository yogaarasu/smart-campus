package com.smartcampus.feature.passwordreset.controller;

import com.smartcampus.feature.passwordreset.dto.PasswordResetDto.*;
import com.smartcampus.feature.passwordreset.service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PasswordResetController {
    private final RequestPasswordResetService requestReset;
    private final CompletePasswordResetService completeReset;
    private final ListResetRequestsService list;
    private final DecideResetRequestService decide;
    private final IssueResetCodeService issue;

    /** Public. Same answer whether or not the account exists. */
    @PostMapping("/auth/forgot-password")
    public Map<String, String> forgot(@Valid @RequestBody ForgotRequest r, HttpServletRequest http) {
        requestReset.request(r, http.getRemoteAddr());
        return Map.of("message", "If the details match an account, your request has been sent for approval.");
    }

    /** Public. */
    @PostMapping("/auth/reset-password")
    public Map<String, String> reset(@Valid @RequestBody CompleteRequest r, HttpServletRequest http) {
        completeReset.complete(r, http.getRemoteAddr());
        return Map.of("message", "Password changed. You can sign in now.");
    }

    @GetMapping("/password-resets") public List<RequestView> pending() { return list.pending(); }

    @PostMapping("/password-resets/{id}/decision")
    public Map<String, Object> decide(@PathVariable String id, @RequestBody DecisionRequest d) {
        CodeResponse c = decide.decide(id, d.approve());
        return c == null ? Map.of("rejected", true) : Map.of("username", c.username(), "code", c.code(), "validMinutes", c.validMinutes());
    }

    @PostMapping("/password-resets/issue") public CodeResponse issue(@Valid @RequestBody IssueRequest r) { return issue.issue(r.username()); }
}
