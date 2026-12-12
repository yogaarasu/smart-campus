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
@Document("students")
public class Student {
    @Id private String id;
    @Ref private String userId;
    @Indexed(unique = true) private String registrationNumber;
    private String name;
    @Ref private String departmentId;
    @Ref private String classId;
    private String email;
    private String phone;
    private String address;
    private String parentName;
    private String bloodGroup;
    private LocalDate dob;
    private String photoFile;
    private String signatureFile;
}
