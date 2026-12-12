package com.smartcampus.repository;

import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.*;
import java.util.*;

public interface SubjectAssignmentRepository extends MongoRepository<SubjectAssignment, String> {
    List<SubjectAssignment> findByClassId(String classId);
    List<SubjectAssignment> findByStaffUserId(String staffUserId);
    boolean existsByClassIdAndStaffUserId(String classId, String staffUserId);
}
