package com.smartcampus.repository;

import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.*;
import java.util.*;

public interface MarkRepository extends MongoRepository<Mark, String> {
    List<Mark> findByExamId(String examId);
    Optional<Mark> findByExamIdAndStudentId(String examId, String studentId);
    List<Mark> findByStudentId(String studentId);
}
