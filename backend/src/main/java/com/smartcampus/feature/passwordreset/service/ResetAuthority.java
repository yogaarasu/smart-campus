package com.smartcampus.feature.passwordreset.service;

import com.smartcampus.common.exception.ApiException;
import com.smartcampus.model.*;
import com.smartcampus.model.enums.Role;
import com.smartcampus.repository.*;
import com.smartcampus.security.AccessGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Who may authorize a password reset:
 * student -> own class tutor or department HOD; tutor/subject staff -> department HOD; HOD -> Principal.
 * The Principal account is recovered only through server configuration.
 */
@Component
@RequiredArgsConstructor
public class ResetAuthority {
    private final StudentRepository students;
    private final ClassRoomRepository classes;
    private final AccessGuard guard;

    public boolean canReset(User approver, User target) {
        if (approver.getId().equals(target.getId())) return false;
        switch (target.getRole()) {
            case STUDENT: {
                if (approver.getRole() == Role.HOD) return guard.sameDepartment(approver, target.getDepartmentId());
                if (approver.getRole() != Role.TUTOR) return false;
                return students.findByUserId(target.getId())
                        .flatMap(s -> classes.findById(s.getClassId()))
                        .map(c -> approver.getId().equals(c.getTutorUserId())).orElse(false);
            }
            case TUTOR:
            case SUBJECT_STAFF:
                return approver.getRole() == Role.HOD && guard.sameDepartment(approver, target.getDepartmentId());
            case HOD:
                return approver.getRole() == Role.PRINCIPAL;
            default:
                return false;
        }
    }

    public void require(User approver, User target) {
        if (!canReset(approver, target)) throw ApiException.forbidden("You are not authorized to reset this user's password");
    }
}
