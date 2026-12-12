package com.smartcampus.feature.attendance.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.attendance.dto.AttendanceDto.CorrectRequest;
import com.smartcampus.model.AttendanceRecord;
import com.smartcampus.repository.AttendanceRecordRepository;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CorrectAttendanceService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final AttendanceRecordRepository records;
    private final AuditService audit;

    /** Tutor/HOD only. Every change is appended to the record's history and the audit log. */
    public AttendanceRecord correct(String recordId, CorrectRequest r) {
        var actor = current.get();
        AttendanceRecord rec = records.findById(recordId).orElseThrow(() -> ApiException.notFound("Attendance record not found"));
        guard.manageableClass(actor, rec.getClassId());
        rec.getHistory().add(Map.of("at", Instant.now().toString(), "by", actor.getFullName(),
                "from", rec.getStatus().name(), "to", r.status().name(), "reason", r.reason()));
        rec.setStatus(r.status());
        rec = records.save(rec);
        audit.log(actor, "CORRECT_ATTENDANCE", "AttendanceRecord", recordId, r.reason());
        return rec;
    }
}
