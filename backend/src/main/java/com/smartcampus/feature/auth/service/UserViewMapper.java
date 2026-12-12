package com.smartcampus.feature.auth.service;

import com.smartcampus.feature.auth.dto.AuthDto.UserView;
import com.smartcampus.model.User;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserViewMapper {
    private final StudentRepository students;

    public UserView toView(User u) {
        String classId = u.getRole() == Role.STUDENT
                ? students.findByUserId(u.getId()).map(s -> s.getClassId()).orElse(null) : null;
        return new UserView(u.getId(), u.getUsername(), u.getFullName(), u.getRole(), u.getDepartmentId(), u.getProfileId(), classId);
    }
}
