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
@Document("id_cards")
public class IdCard {
    @Id private String id;
    @Indexed(unique = true) @Ref private String studentId;
    @Indexed(unique = true) private String idNumber;
    @Indexed(unique = true) private String qrToken;
    private LocalDate validFrom;
    private LocalDate validTill;
    @Ref private String issuedBy;
}
