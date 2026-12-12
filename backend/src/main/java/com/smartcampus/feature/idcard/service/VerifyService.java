package com.smartcampus.feature.idcard.service;

import com.smartcampus.common.exception.ApiException;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.ApprovalStatus;
import com.smartcampus.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

/** Public QR verification: returns only what a gate guard needs, never contact details. */
@Service
@RequiredArgsConstructor
public class VerifyService {
    private final IdCardRepository cards;
    private final BusPassRepository passes;
    private final StudentRepository students;
    private final DepartmentRepository departments;

    public Map<String, Object> idCard(String token) {
        IdCard c = cards.findByQrToken(token).orElseThrow(() -> ApiException.notFound("Card not found"));
        return view(c.getStudentId(), c.getIdNumber(), c.getValidTill(), true, "ID card");
    }

    public Map<String, Object> busPass(String token) {
        BusPass p = passes.findByQrToken(token).orElseThrow(() -> ApiException.notFound("Pass not found"));
        return view(p.getStudentId(), p.getPassNumber(), p.getValidTill(), p.getStatus() == ApprovalStatus.APPROVED, "Bus pass");
    }

    private Map<String, Object> view(String studentId, String number, LocalDate till, boolean approved, String kind) {
        Student s = students.findById(studentId).orElseThrow(() -> ApiException.notFound("Student not found"));
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("kind", kind);
        m.put("number", number);
        m.put("name", s.getName());
        m.put("registrationNumber", s.getRegistrationNumber());
        m.put("department", departments.findById(s.getDepartmentId()).map(Department::getName).orElse(""));
        m.put("validTill", till);
        m.put("valid", approved && till != null && !till.isBefore(LocalDate.now()));
        return m;
    }
}
