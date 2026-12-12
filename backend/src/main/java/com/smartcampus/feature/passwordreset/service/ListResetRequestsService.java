package com.smartcampus.feature.passwordreset.service;

import com.smartcampus.feature.passwordreset.dto.PasswordResetDto.RequestView;
import com.smartcampus.model.PasswordResetRequest;
import com.smartcampus.model.enums.*;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ListResetRequestsService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final PasswordResetRequestRepository resets;
    private final ClassRoomRepository classes;

    /** Pending requests the signed-in approver is allowed to decide. */
    public List<RequestView> pending() {
        var u = current.get();
        guard.requireRole(u, Role.PRINCIPAL, Role.HOD, Role.TUTOR);
        Set<String> myClasses = u.getRole() == Role.TUTOR
                ? classes.findByTutorUserId(u.getId()).stream().map(c -> c.getId()).collect(Collectors.toSet()) : Set.of();
        return resets.findByStatus(ResetStatus.PENDING).stream().filter((PasswordResetRequest r) -> switch (u.getRole()) {
            case PRINCIPAL -> r.getRole() == Role.HOD;
            case HOD -> r.getRole() != Role.HOD && guard.sameDepartment(u, r.getDepartmentId());
            default -> r.getRole() == Role.STUDENT && r.getClassId() != null && myClasses.contains(r.getClassId());
        }).map(r -> new RequestView(r.getId(), r.getUsername(), r.getFullName(), r.getRole(), r.getCreatedAt())).toList();
    }
}
