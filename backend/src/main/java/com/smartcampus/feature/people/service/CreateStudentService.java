package com.smartcampus.feature.people.service;

import com.smartcampus.common.*;
import com.smartcampus.feature.people.dto.PeopleDto.StudentRequest;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateStudentService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final UserFactory userFactory;
    private final UserRepository users;
    private final StudentRepository students;
    private final AuditService audit;

    /** Allowed for HOD of the department and the class tutor. Login username = registration number. */
    public Student create(StudentRequest r) {
        var actor = current.get();
        ClassRoom c = guard.manageableClass(actor, r.classId());
        if (actor.getRole() == Role.PRINCIPAL) guard.requireRole(actor, Role.HOD, Role.TUTOR);

        User u = userFactory.create(r.registrationNumber(), r.name(), r.email(), r.password(), Role.STUDENT, c.getDepartmentId());
        Student s = new Student();
        s.setUserId(u.getId());
        s.setRegistrationNumber(r.registrationNumber());
        s.setName(r.name().trim());
        s.setDepartmentId(c.getDepartmentId());
        s.setClassId(c.getId());
        s.setEmail(r.email());
        s.setPhone(r.phone());
        s.setParentName(r.parentName());
        s.setAddress(r.address());
        s.setBloodGroup(r.bloodGroup());
        s.setDob(r.dob());
        s = students.save(s);
        u.setProfileId(s.getId());
        users.save(u);
        audit.log(actor, "CREATE", "Student", s.getId(), s.getRegistrationNumber());
        return s;
    }
}
