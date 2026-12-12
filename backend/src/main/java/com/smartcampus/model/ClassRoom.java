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
@Document("classes")
@CompoundIndex(name = "uniq_class", def = "{\"programmeId\":1,\"sessionId\":1,\"studyYear\":1,\"shift\":1,\"section\":1}", unique = true)
public class ClassRoom {
    @Id private String id;
    @Ref private String departmentId;
    @Ref private String programmeId;
    @Ref private String sessionId;
    private int studyYear;
    private Shift shift;
    private String section;
    private String displayName;
    @Ref private String tutorUserId;
}
