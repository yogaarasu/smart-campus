package com.smartcampus.feature.timetable.service;

import com.smartcampus.common.AuditService;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.feature.timetable.dto.TimetableDto.EntryRequest;
import com.smartcampus.model.*;
import com.smartcampus.repository.*;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SaveTimetableEntryService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final TimetableRepository timetables;
    private final SubjectRepository subjects;
    private final SubjectAssignmentRepository assignments;
    private final UserRepository users;
    private final AuditService audit;

    /** Creates or replaces one slot. The staff member must already be assigned to the subject for this class. */
    public Timetable save(EntryRequest r) {
        var actor = current.get();
        ClassRoom c = guard.manageableClass(actor, r.classId());
        if (!r.endTime().isAfter(r.startTime())) throw ApiException.badRequest("End time must be after start time");
        Subject s = subjects.findById(r.subjectId()).orElseThrow(() -> ApiException.notFound("Subject not found"));
        User staff = users.findById(r.staffUserId()).orElseThrow(() -> ApiException.notFound("Staff not found"));
        boolean assigned = assignments.findByClassId(c.getId()).stream()
                .anyMatch(a -> a.getSubjectId().equals(s.getId()) && a.getStaffUserId().equals(staff.getId()));
        if (!assigned) throw ApiException.badRequest("Assign this staff member to the subject for this class first");

        Timetable t = timetables.findByClassIdAndDayOfWeekAndPeriod(c.getId(), r.dayOfWeek(), r.period()).orElseGet(Timetable::new);
        t.setClassId(c.getId());
        t.setDayOfWeek(r.dayOfWeek());
        t.setPeriod(r.period());
        t.setSubjectId(s.getId());
        t.setSubjectCode(s.getCode());
        t.setSubjectName(s.getName());
        t.setStaffUserId(staff.getId());
        t.setStaffName(staff.getFullName());
        t.setStartTime(r.startTime());
        t.setEndTime(r.endTime());
        t = timetables.save(t);
        audit.log(actor, "SAVE_TIMETABLE", "Timetable", t.getId(), r.dayOfWeek() + " P" + r.period());
        return t;
    }
}
