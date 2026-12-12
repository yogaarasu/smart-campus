package com.smartcampus.repository;

import com.smartcampus.model.PasswordResetRequest;
import com.smartcampus.model.enums.ResetStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.*;

public interface PasswordResetRequestRepository extends MongoRepository<PasswordResetRequest, String> {
    List<PasswordResetRequest> findByStatus(ResetStatus status);
    List<PasswordResetRequest> findByUserIdAndStatusIn(String userId, Collection<ResetStatus> statuses);
    Optional<PasswordResetRequest> findFirstByUserIdAndStatusOrderByCreatedAtDesc(String userId, ResetStatus status);
}
