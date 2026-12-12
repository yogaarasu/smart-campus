package com.smartcampus.feature.org.controller;

import com.smartcampus.feature.org.dto.OrgDto.*;
import com.smartcampus.feature.org.service.*;
import com.smartcampus.model.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrgController {
    private final CreateDepartmentService createDepartment;
    private final ListDepartmentsService listDepartments;
    private final AssignHodService assignHod;
    private final CreateProgrammeService createProgramme;
    private final ListProgrammesService listProgrammes;
    private final CreateSessionService createSession;
    private final ListSessionsService listSessions;
    private final CreateClassService createClass;
    private final ListClassesService listClasses;
    private final AssignTutorService assignTutor;

    @PostMapping("/departments") public Department createDepartment(@Valid @RequestBody DepartmentRequest r) { return createDepartment.create(r); }
    @GetMapping("/departments") public List<Department> departments() { return listDepartments.list(); }
    @PostMapping("/departments/{id}/hod") public Department hod(@PathVariable String id, @Valid @RequestBody HodRequest r) { return assignHod.assign(id, r); }

    @PostMapping("/programmes") public Programme createProgramme(@Valid @RequestBody ProgrammeRequest r) { return createProgramme.create(r); }
    @GetMapping("/programmes") public List<Programme> programmes(@RequestParam String departmentId) { return listProgrammes.list(departmentId); }

    @PostMapping("/sessions") public AcademicSession createSession(@Valid @RequestBody SessionRequest r) { return createSession.create(r); }
    @GetMapping("/sessions") public List<AcademicSession> sessions() { return listSessions.list(); }

    @PostMapping("/classes") public ClassRoom createClass(@Valid @RequestBody ClassRequest r) { return createClass.create(r); }
    @GetMapping("/classes") public List<ClassRoom> classes(@RequestParam(required = false) String departmentId) { return listClasses.list(departmentId); }
    @PutMapping("/classes/{id}/tutor") public ClassRoom tutor(@PathVariable String id, @Valid @RequestBody TutorRequest r) { return assignTutor.assign(id, r.tutorUserId()); }
}
