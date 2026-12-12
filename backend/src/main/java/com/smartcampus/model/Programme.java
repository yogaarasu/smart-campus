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
@Document("programmes")
@CompoundIndex(name = "uniq_dept_type_name", def = "{\"departmentId\":1,\"type\":1,\"name\":1}", unique = true)
public class Programme {
    @Id private String id;
    @Ref private String departmentId;
    private ProgrammeType type;
    private String name;
}
