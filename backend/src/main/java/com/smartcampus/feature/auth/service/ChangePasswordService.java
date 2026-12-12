package com.smartcampus.feature.auth.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.auth.dto.AuthDto.ChangePasswordRequest;
import com.smartcampus.repository.UserRepository;
import com.smartcampus.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChangePasswordService {
    private final CurrentUser current;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuditService audit;

    public void change(ChangePasswordRequest r) {
        var u = current.get();
        if (!encoder.matches(r.currentPassword(), u.getPasswordHash())) throw ApiException.badRequest("Current password is incorrect");
        u.setPasswordHash(encoder.encode(r.newPassword()));
        users.save(u);
        audit.log(u, "PASSWORD_CHANGE", "User", u.getId(), null);
    }
}
