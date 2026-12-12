package com.smartcampus.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.*;

/** Campus-local date/time so "today" and "current hour" do not depend on the server timezone. */
@Component
public class Clock {
    private final ZoneId zone;

    public Clock(@Value("${app.zone}") String zone) { this.zone = ZoneId.of(zone); }

    public LocalDate today() { return LocalDate.now(zone); }
    public LocalTime now() { return LocalTime.now(zone); }
}
