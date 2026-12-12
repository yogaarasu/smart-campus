package com.smartcampus.repository;

import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.*;
import java.util.*;

public interface IdCardRepository extends MongoRepository<IdCard, String> {
    Optional<IdCard> findByStudentId(String studentId);
    Optional<IdCard> findByQrToken(String token);
}
