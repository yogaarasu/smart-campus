package com.smartcampus.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.smartcampus.model.enums.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.*;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/** One "forgot password" case. The one-time code is stored only as a BCrypt hash. */
@Getter @Setter @NoArgsConstructor
@Document("password_reset_requests")
@CompoundIndex(name = "idx_reset_user_status", def = "{\"userId\":1,\"status\":1}")
public class PasswordResetRequest {
    @Id private String id;
    @Ref private String userId;
    private String username;
    private String fullName;
    private Role role;
    @Ref private String departmentId;
    @Ref private String classId;
    private ResetStatus status = ResetStatus.PENDING;
    @JsonIgnore private String codeHash;
    private Instant codeExpiresAt;
    private int attempts;
    @Ref private String decidedBy;
    @Indexed(expireAfterSeconds = 2592000) private Instant createdAt = Instant.now();
}
