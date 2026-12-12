package com.smartcampus.repository;

import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.*;
import java.util.*;

public interface BusPassRepository extends MongoRepository<BusPass, String> {
    List<BusPass> findByStudentIdOrderByCreatedAtDesc(String studentId);
    List<BusPass> findByDepartmentIdOrderByCreatedAtDesc(String departmentId);
    Optional<BusPass> findByQrToken(String token);
    List<BusPass> findAllByOrderByCreatedAtDesc();
}
