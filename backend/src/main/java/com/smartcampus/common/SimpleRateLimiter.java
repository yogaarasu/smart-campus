package com.smartcampus.common;

import com.smartcampus.common.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** In-memory fixed-window limiter for public endpoints. Use a gateway or Redis when running several servers. */
@Component
public class SimpleRateLimiter {
    private record Bucket(int count, Instant start) {}
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public void hit(String key, int max, Duration window) {
        Instant now = Instant.now();
        Bucket b = buckets.merge(key, new Bucket(1, now),
                (old, fresh) -> old.start().plus(window).isBefore(now) ? fresh : new Bucket(old.count() + 1, old.start()));
        if (b.count() > max) throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many attempts. Please wait a while and try again");
    }
}
