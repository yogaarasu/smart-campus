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
@Document("notifications")
@CompoundIndex(name = "idx_notif_user", def = "{\"userId\":1,\"createdAt\":-1}")
public class Notification {
    @Id private String id;
    @Ref private String userId;
    private String title;
    private String body;
    private boolean read;
    private Instant createdAt = Instant.now();
}
