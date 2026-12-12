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
@Document("marks")
@CompoundIndex(name = "uniq_mark", def = "{\"examId\":1,\"studentId\":1}", unique = true)
public class Mark {
    @Id private String id;
    @Ref private String examId;
    @Ref private String studentId;
    private int internal;
    private int external;
    @Ref private String enteredBy;
    private Instant updatedAt = Instant.now();
}
