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
@Document("attendance_permissions")
@CompoundIndex(name = "uniq_perm", def = "{\"classId\":1,\"staffUserId\":1,\"period\":1,\"date\":1}", unique = true)
public class AttendancePermission {
    @Id private String id;
    @Ref private String classId;
    @Ref private String staffUserId;
    private int period;
    private LocalDate date;
    @Ref private String grantedBy;
    private boolean active = true;
}
