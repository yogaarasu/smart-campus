package com.smartcampus.common;

import com.smartcampus.model.User;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Creates the first Principal on an empty database. The Principal cannot use "forgot password"
 * (nobody is above them), so recovery is: set PRINCIPAL_PASSWORD_RESET=true in .env for one start-up.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    @Value("${app.seed.principal-username}") private String username;
    @Value("${app.seed.principal-password}") private String password;
    @Value("${app.seed.principal-password-reset}") private boolean reset;

    @Override
    public void run(String... args) {
        List<User> principals = users.findByRole(Role.PRINCIPAL);
        if (principals.isEmpty()) {
            User u = new User();
            u.setUsername(username);
            u.setFullName("Principal / Controller");
            u.setRole(Role.PRINCIPAL);
            u.setPasswordHash(encoder.encode(password));
            users.save(u);
        } else if (reset) {
            User u = principals.get(0);
            u.setPasswordHash(encoder.encode(password));
            users.save(u);
        }
    }
}
