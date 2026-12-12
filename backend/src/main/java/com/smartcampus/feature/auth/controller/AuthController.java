package com.smartcampus.feature.auth.controller;

import com.smartcampus.feature.auth.dto.AuthDto.*;
import com.smartcampus.feature.auth.service.*;
import com.smartcampus.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final LoginService login;
    private final ChangePasswordService changePassword;
    private final UserViewMapper mapper;
    private final CurrentUser current;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest r) { return login.login(r); }

    @GetMapping("/me")
    public UserView me() { return mapper.toView(current.get()); }

    @PostMapping("/change-password")
    public void change(@Valid @RequestBody ChangePasswordRequest r) { changePassword.change(r); }
}
