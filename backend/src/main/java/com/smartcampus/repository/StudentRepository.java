package com.smartcampus.repository;

import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.*;
import java.util.*;

public interface StudentRepository extends MongoRepository<Student, String> {
    Optional<Student> findByUserId(String userId);
    List<Student> findByClassId(String classId);
    Page<Student> findByClassId(String classId, Pageable p);
    Page<Student> findByDepartmentId(String departmentId, Pageable p);
    Page<Student> findByDepartmentIdAndNameContainingIgnoreCase(String departmentId, String name, Pageable p);
    Page<Student> findByClassIdAndNameContainingIgnoreCase(String classId, String name, Pageable p);
    long countByDepartmentId(String departmentId);
    long countByClassId(String classId);
}
