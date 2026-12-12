package com.smartcampus.repository;

import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.*;
import java.util.*;

public interface ResultRequestRepository extends MongoRepository<ResultRequest, String> {
    List<ResultRequest> findByStudentId(String studentId);
    List<ResultRequest> findByExamId(String examId);
}
