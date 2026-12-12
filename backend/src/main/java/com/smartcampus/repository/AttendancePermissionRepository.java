package com.smartcampus.repository;

import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.*;
import java.util.*;

public interface AttendancePermissionRepository extends MongoRepository<AttendancePermission, String> {
    List<AttendancePermission> findByClassId(String classId);
    List<AttendancePermission> findByStaffUserIdAndActiveTrue(String staffUserId);
    Optional<AttendancePermission> findByClassIdAndStaffUserIdAndPeriodAndDate(String c, String s, int p, LocalDate d);
    List<AttendancePermission> findByClassIdAndStaffUserIdAndPeriodAndActiveTrue(String c, String s, int p);
}
