package com.smartcampus.model;

import com.smartcampus.model.enums.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.*;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.*;
import java.util.*;

@Getter @Setter @NoArgsConstructor
@Document("leave_requests")
public class LeaveRequest {
    @Id private String id;
    @Ref private String requesterUserId;
    private String requesterName;
    private Role requesterRole;
    @Ref private String departmentId;
    @Ref private String classId;
    private LocalDate fromDate;
    private LocalDate toDate;
    private String reason;
    private ApprovalStatus status = ApprovalStatus.PENDING;
    @Ref private String decidedBy;
    private Instant createdAt = Instant.now();
}
