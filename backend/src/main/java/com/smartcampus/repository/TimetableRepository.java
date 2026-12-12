package com.smartcampus.repository;

import com.smartcampus.model.*;
import com.smartcampus.model.enums.*;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.time.*;
import java.util.*;

public interface TimetableRepository extends MongoRepository<Timetable, String> {
    List<Timetable> findByClassId(String classId);
    Optional<Timetable> findByClassIdAndDayOfWeekAndPeriod(String classId, DayOfWeek d, int period);
    List<Timetable> findByClassIdAndDayOfWeekOrderByPeriod(String classId, DayOfWeek d);
    List<Timetable> findByStaffUserId(String staffUserId);
}
