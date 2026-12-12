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
@Document("users")
public class User {
    @Id private String id;
    @Indexed(unique = true) private String username;
    private String fullName;
    private String email;
    @JsonIgnore private String passwordHash;
    private Role role;
    @Ref private String departmentId;
    @Ref private String profileId;
    private boolean active = true;
    private Instant createdAt = Instant.now();
}
