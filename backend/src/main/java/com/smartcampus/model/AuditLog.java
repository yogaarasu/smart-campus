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
@Document("audit_logs")
public class AuditLog {
    @Id private String id;
    @Ref private String actorId;
    private String actorName;
    private String action;
    private String entity;
    private String entityId;
    private String detail;
    private Instant at = Instant.now();
}
