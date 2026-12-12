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
@Document("class_updates")
@CompoundIndex(name = "idx_update_class_date", def = "{\"classId\":1,\"date\":-1,\"period\":1}")
public class ClassUpdate {
    @Id private String id;
    @Ref private String classId;
    private LocalDate date;
    private int period;
    @Ref private String staffUserId;
    private String staffName;
    private ClassUpdateType type;
    private String message;
    private Instant createdAt = Instant.now();
}
