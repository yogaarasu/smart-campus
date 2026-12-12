package com.smartcampus.repository;

import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.*;
import java.util.*;

public interface ClassRoomRepository extends MongoRepository<ClassRoom, String> {
    List<ClassRoom> findByDepartmentId(String departmentId);
    List<ClassRoom> findByTutorUserId(String tutorUserId);
    long countByDepartmentId(String departmentId);
}
