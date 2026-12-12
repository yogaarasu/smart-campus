package com.smartcampus.feature.people.service;

import com.smartcampus.model.StaffProfile;
import com.smartcampus.repository.StaffProfileRepository;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListStaffService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final StaffProfileRepository staff;

    public List<StaffProfile> list(String departmentId) {
        guard.requireDepartmentMember(current.get(), departmentId);
        return staff.findByDepartmentId(departmentId);
    }
}
