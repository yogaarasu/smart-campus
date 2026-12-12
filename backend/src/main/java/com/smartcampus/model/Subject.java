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
@Document("subjects")
@CompoundIndex(name = "uniq_subject_code", def = "{\"departmentId\":1,\"code\":1}", unique = true)
public class Subject {
    @Id private String id;
    @Ref private String departmentId;
    private String code;
    private String name;
}
