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
@Document("examinations")
@CompoundIndex(name = "uniq_exam", def = "{\"classId\":1,\"semester\":1,\"subjectCode\":1}", unique = true)
public class Examination {
    @Id private String id;
    @Ref private String classId;
    @Ref private String departmentId;
    private int semester;
    private String subjectCode;
    private String subjectName;
    private int internalMax;
    private int externalMax;
    private int totalMax;
    private int passMark;
    @Ref private String markEntryStaffId;
    private ExamStatus status = ExamStatus.DRAFT;
    @Ref private String createdBy;
}
