package com.smartcampus.feature.people.controller;

import com.smartcampus.common.FileStorageService;
import com.smartcampus.feature.people.dto.PeopleDto.*;
import com.smartcampus.feature.people.service.*;
import com.smartcampus.model.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PeopleController {
    private final CreateStaffService createStaff;
    private final ListStaffService listStaff;
    private final CreateStudentService createStudent;
    private final UpdateStudentService updateStudent;
    private final GetStudentService getStudent;
    private final ListStudentsService listStudents;
    private final UploadStudentFileService uploadStudentFile;
    private final UploadStaffSignatureService uploadSignature;
    private final SubjectServices subjects;
    private final FileStorageService storage;

    @PostMapping("/staff") public StaffProfile createStaff(@Valid @RequestBody StaffRequest r) { return createStaff.create(r); }
    @GetMapping("/staff") public List<StaffProfile> staff(@RequestParam String departmentId) { return listStaff.list(departmentId); }
    @PostMapping("/staff/me/signature") public StaffProfile signature(@RequestParam MultipartFile file) { return uploadSignature.upload(file); }

    @PostMapping("/students") public Student createStudent(@Valid @RequestBody StudentRequest r) { return createStudent.create(r); }
    @GetMapping("/students") public Page<Student> students(@RequestParam(required = false) String classId, @RequestParam(required = false) String departmentId,
                                                            @RequestParam(required = false) String q, @RequestParam(defaultValue = "0") int page,
                                                            @RequestParam(defaultValue = "20") int size) { return listStudents.list(classId, departmentId, q, page, size); }
    @GetMapping("/students/me") public Student me() { return getStudent.me(); }
    @GetMapping("/students/{id}") public Student one(@PathVariable String id) { return getStudent.get(id); }
    @PutMapping("/students/{id}") public Student update(@PathVariable String id, @Valid @RequestBody StudentUpdate r) { return updateStudent.update(id, r); }
    @PostMapping("/students/{id}/photo") public Student photo(@PathVariable String id, @RequestParam MultipartFile file) { return uploadStudentFile.upload(id, "photo", file); }
    @PostMapping("/students/{id}/signature") public Student sign(@PathVariable String id, @RequestParam MultipartFile file) { return uploadStudentFile.upload(id, "signature", file); }

    @PostMapping("/subjects") public Subject createSubject(@Valid @RequestBody SubjectRequest r) { return subjects.create(r); }
    @GetMapping("/subjects") public List<Subject> subjects(@RequestParam String departmentId) { return subjects.list(departmentId); }
    @PostMapping("/subject-assignments") public SubjectAssignment assign(@Valid @RequestBody SubjectAssignRequest r) { return subjects.assign(r); }
    @GetMapping("/subject-assignments") public List<SubjectAssignment> assignments(@RequestParam String classId) { return subjects.listAssignments(classId); }

    /** Image files are served only to signed-in users; filenames are random UUIDs. */
    @GetMapping("/files/{name}")
    public ResponseEntity<Resource> file(@PathVariable String name) {
        MediaType t = name.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(t).header("X-Content-Type-Options", "nosniff").body(storage.load(name));
    }
}
