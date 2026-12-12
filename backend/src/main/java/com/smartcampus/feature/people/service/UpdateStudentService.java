package com.smartcampus.feature.people.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.feature.people.dto.PeopleDto.StudentUpdate;
import com.smartcampus.model.Student;
import com.smartcampus.repository.StudentRepository;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UpdateStudentService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final StudentRepository students;
    private final AuditService audit;

    public Student update(String studentId, StudentUpdate r) {
        var actor = current.get();
        Student s = guard.manageableStudent(actor, studentId);
        s.setName(r.name().trim());
        s.setEmail(r.email());
        s.setPhone(r.phone());
        s.setParentName(r.parentName());
        s.setAddress(r.address());
        s.setBloodGroup(r.bloodGroup());
        s.setDob(r.dob());
        s = students.save(s);
        audit.log(actor, "UPDATE", "Student", s.getId(), s.getRegistrationNumber());
        return s;
    }
}
