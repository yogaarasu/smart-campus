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
@Document("attendance_records")
@CompoundIndex(name = "uniq_att", def = "{\"classId\":1,\"studentId\":1,\"date\":1,\"period\":1}", unique = true)
@CompoundIndex(name = "idx_att_student_date", def = "{\"studentId\":1,\"date\":-1}")
public class AttendanceRecord {
    @Id private String id;
    @Ref private String classId;
    @Ref private String studentId;
    private LocalDate date;
    private int period;
    private AttendanceStatus status;
    @Ref private String subjectId;
    @Ref private String markedBy;
    private Instant markedAt = Instant.now();
    private List<Map<String, Object>> history = new ArrayList<>();
}
