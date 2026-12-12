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
@Document("bus_passes")
@CompoundIndex(name = "idx_pass_student", def = "{\"studentId\":1,\"createdAt\":-1}")
public class BusPass {
    @Id private String id;
    @Ref private String studentId;
    @Ref private String departmentId;
    private String fromLocation;
    private String toLocation;
    private String route;
    private ApprovalStatus status = ApprovalStatus.PENDING;
    private String passNumber;
    private String qrToken;
    private LocalDate validFrom;
    private LocalDate validTill;
    @Ref private String decidedBy;
    private Instant createdAt = Instant.now();
}
