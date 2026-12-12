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
@Document("staff_profiles")
public class StaffProfile {
    @Id private String id;
    @Ref private String userId;
    @Indexed(unique = true) private String employeeId;
    @Ref private String departmentId;
    private String name;
    private String designation;
    private String phone;
    private String qualification;
    private String signatureFile;
    private Role role;
}
