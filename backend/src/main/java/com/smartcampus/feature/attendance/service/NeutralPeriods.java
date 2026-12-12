package com.smartcampus.feature.attendance.service;

import com.smartcampus.model.ClassUpdate;
import com.smartcampus.model.enums.ClassUpdateType;
import com.smartcampus.repository.ClassUpdateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;

/**
 * Periods that must NOT count against students: the latest update for that date+period says the staff is absent,
 * the class is cancelled or the hour is free (a later substitute assignment makes the period count again).
 */
@Component
@RequiredArgsConstructor
public class NeutralPeriods {
    private static final Set<ClassUpdateType> NEUTRAL =
            Set.of(ClassUpdateType.NOT_COMING_TODAY, ClassUpdateType.CLASS_CANCELLED, ClassUpdateType.FREE_HOUR_CONFIRMED);
    private final ClassUpdateRepository updates;

    public static String key(LocalDate d, int period) { return d + "#" + period; }

    /** Latest status-defining update per date+period. */
    public Map<String, ClassUpdate> latest(String classId, LocalDate from, LocalDate to) {
        Map<String, ClassUpdate> m = new HashMap<>();
        updates.findByClassIdAndDateBetween(classId, from, to).stream()
                .sorted(Comparator.comparing(ClassUpdate::getCreatedAt))
                .forEach(u -> m.put(key(u.getDate(), u.getPeriod()), u));
        return m;
    }

    public Set<String> neutralKeys(String classId, LocalDate from, LocalDate to) {
        Set<String> keys = new HashSet<>();
        latest(classId, from, to).forEach((k, u) -> { if (NEUTRAL.contains(u.getType())) keys.add(k); });
        return keys;
    }

    public boolean isNeutral(ClassUpdate u) { return u != null && NEUTRAL.contains(u.getType()); }
}
