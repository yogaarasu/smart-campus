package com.smartcampus.feature.attendance.service;

import com.smartcampus.feature.attendance.dto.AttendanceDto.StudentSummary;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.AttendanceStatus;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class AttendanceMath {
    /** PRESENT, LATE and ON_DUTY count as attended. Neutral periods are excluded from the total. */
    public StudentSummary summarize(Student s, List<AttendanceRecord> records, Set<String> neutral) {
        long total = 0, attended = 0;
        for (AttendanceRecord r : records) {
            if (neutral.contains(NeutralPeriods.key(r.getDate(), r.getPeriod()))) continue;
            total++;
            if (r.getStatus() != AttendanceStatus.ABSENT) attended++;
        }
        double pct = total == 0 ? 0 : Math.round(attended * 10000.0 / total) / 100.0;
        return new StudentSummary(s.getId(), s.getName(), s.getRegistrationNumber(), attended, total, pct);
    }
}
