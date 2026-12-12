package com.smartcampus.security;

import com.smartcampus.model.User;
import com.smartcampus.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/** Turns a bearer token into an Authentication whose principal is the live User document. */
@Component
@RequiredArgsConstructor
public class AuthTokenResolver {
    private final JwtService jwt;
    private final UserRepository users;

    public Optional<Authentication> resolve(String header) {
        if (header == null || !header.startsWith("Bearer ")) return Optional.empty();
        return jwt.validate(header.substring(7))
                .flatMap(users::findByUsername)
                .filter(User::isActive)
                .map(u -> new UsernamePasswordAuthenticationToken(u, null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name()))));
    }
}
