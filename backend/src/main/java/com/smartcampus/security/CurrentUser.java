package com.smartcampus.security;

import com.smartcampus.common.exception.ApiException;
import com.smartcampus.model.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Single place to read the signed-in user inside services. */
@Component
public class CurrentUser {
    public User get() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !(a.getPrincipal() instanceof User u)) throw ApiException.unauthorized();
        return u;
    }
}
