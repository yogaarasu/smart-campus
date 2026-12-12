package com.smartcampus.feature.auth.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.auth.dto.AuthDto.*;
import com.smartcampus.model.User;
import com.smartcampus.repository.UserRepository;
import com.smartcampus.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoginService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final LoginAttemptLimiter limiter;
    private final UserViewMapper mapper;
    private final AuditService audit;

    public LoginResponse login(LoginRequest req) {
        limiter.check(req.username());
        User u = users.findByUsername(req.username()).filter(User::isActive).orElse(null);
        if (u == null || !encoder.matches(req.password(), u.getPasswordHash())) {
            limiter.fail(req.username());
            throw new ApiException(org.springframework.http.HttpStatus.UNAUTHORIZED, "Wrong username or password");
        }
        limiter.clear(req.username());
        audit.log(u, "LOGIN", "User", u.getId(), null);
        return new LoginResponse(jwt.issue(u.getUsername(), u.getRole().name()), mapper.toView(u));
    }
}
