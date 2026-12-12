package com.smartcampus.feature.auth.service;

import com.smartcampus.common.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Simple in-memory brute-force guard: 5 failures per username in 15 minutes. Use Redis for multi-node deployments. */
@Component
public class LoginAttemptLimiter {
    private static final int MAX = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);
    private record Entry(int count, Instant first) {}
    private final Map<String, Entry> attempts = new ConcurrentHashMap<>();

    public void check(String username) {
        Entry e = attempts.get(username.toLowerCase());
        if (e != null && e.first().plus(WINDOW).isAfter(Instant.now()) && e.count() >= MAX)
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many failed attempts. Try again in 15 minutes");
    }

    public void fail(String username) {
        attempts.merge(username.toLowerCase(), new Entry(1, Instant.now()), (old, n) ->
                old.first().plus(WINDOW).isBefore(Instant.now()) ? n : new Entry(old.count() + 1, old.first()));
    }

    public void clear(String username) { attempts.remove(username.toLowerCase()); }
}
