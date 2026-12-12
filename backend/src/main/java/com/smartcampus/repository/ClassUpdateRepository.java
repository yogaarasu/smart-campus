package com.smartcampus.repository;

import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.*;
import java.util.*;

public interface ClassUpdateRepository extends MongoRepository<ClassUpdate, String> {
    List<ClassUpdate> findByClassIdAndDateOrderByCreatedAtAsc(String classId, LocalDate date);
    List<ClassUpdate> findByClassIdAndDateBetween(String classId, LocalDate from, LocalDate to);
}
