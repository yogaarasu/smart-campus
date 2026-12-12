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
@Document("result_requests")
public class ResultRequest {
    @Id private String id;
    @Ref private String studentId;
    @Ref private String examId;
    private String message;
    private int claimedInternal;
    private int claimedExternal;
    private RequestStatus status = RequestStatus.OPEN;
    private String reviewNote;
    private Instant createdAt = Instant.now();
}
