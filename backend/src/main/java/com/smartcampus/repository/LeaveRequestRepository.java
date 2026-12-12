package com.smartcampus.repository;

import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.*;
import java.util.*;

public interface LeaveRequestRepository extends MongoRepository<LeaveRequest, String> {
    List<LeaveRequest> findByRequesterUserIdOrderByCreatedAtDesc(String userId);
    List<LeaveRequest> findByDepartmentIdOrderByCreatedAtDesc(String departmentId);
    List<LeaveRequest> findByClassIdOrderByCreatedAtDesc(String classId);
    List<LeaveRequest> findAllByOrderByCreatedAtDesc();
}
