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
@Document("timetables")
@CompoundIndex(name = "uniq_slot", def = "{\"classId\":1,\"dayOfWeek\":1,\"period\":1}", unique = true)
public class Timetable {
    @Id private String id;
    @Ref private String classId;
    private DayOfWeek dayOfWeek;
    private int period;
    @Ref private String subjectId;
    private String subjectCode;
    private String subjectName;
    @Ref private String staffUserId;
    private String staffName;
    private LocalTime startTime;
    private LocalTime endTime;
}
