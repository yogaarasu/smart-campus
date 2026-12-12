package com.smartcampus.repository;

import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.*;
import java.util.*;

public interface ExaminationRepository extends MongoRepository<Examination, String> {
    List<Examination> findByClassId(String classId);
    List<Examination> findByClassIdAndStatus(String classId, ExamStatus status);
    List<Examination> findByDepartmentId(String departmentId);
    List<Examination> findByMarkEntryStaffId(String staffId);
}
