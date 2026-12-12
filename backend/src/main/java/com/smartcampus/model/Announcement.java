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
@Document("announcements")
public class Announcement {
    @Id private String id;
    private AnnouncementScope scope;
    @Ref private String scopeId;
    private String title;
    private String body;
    @Ref private String createdBy;
    private String createdByName;
    private Instant createdAt = Instant.now();
}
