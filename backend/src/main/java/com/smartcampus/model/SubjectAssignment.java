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
@Document("subject_assignments")
@CompoundIndex(name = "uniq_subj_assign", def = "{\"classId\":1,\"subjectId\":1,\"staffUserId\":1}", unique = true)
public class SubjectAssignment {
    @Id private String id;
    @Ref private String classId;
    @Ref private String subjectId;
    @Ref private String staffUserId;
}
