package com.smartcampus.common;

import com.smartcampus.common.exception.ApiException;
import com.smartcampus.model.User;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Shared helper to create login accounts for HODs, staff and students. */
@Component
@RequiredArgsConstructor
public class UserFactory {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public User create(String username, String fullName, String email, String rawPassword, Role role, String departmentId) {
        if (users.existsByUsername(username)) throw ApiException.conflict("Username '" + username + "' is already taken");
        User u = new User();
        u.setUsername(username);
        u.setFullName(fullName);
        u.setEmail(email);
        u.setRole(role);
        u.setDepartmentId(departmentId);
        u.setPasswordHash(encoder.encode(rawPassword));
        return users.save(u);
    }
}
