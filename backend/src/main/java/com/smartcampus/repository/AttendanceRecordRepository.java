package com.smartcampus.repository;

import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.*;
import java.util.*;

public interface AttendanceRecordRepository extends MongoRepository<AttendanceRecord, String> {
    List<AttendanceRecord> findByClassIdAndDate(String classId, LocalDate date);
    List<AttendanceRecord> findByClassIdAndDateAndPeriod(String classId, LocalDate date, int period);
    List<AttendanceRecord> findByClassIdAndDateBetween(String classId, LocalDate from, LocalDate to);
    List<AttendanceRecord> findByStudentIdAndDateBetween(String studentId, LocalDate from, LocalDate to);
    Optional<AttendanceRecord> findByClassIdAndStudentIdAndDateAndPeriod(String c, String s, LocalDate d, int p);
}
