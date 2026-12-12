package com.smartcampus.feature.people.service;

import com.smartcampus.common.*;
import com.smartcampus.model.Student;
import com.smartcampus.repository.StudentRepository;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class UploadStudentFileService {
    private final CurrentUser current;
    private final AccessGuard guard;
    private final StudentRepository students;
    private final FileStorageService storage;
    private final AuditService audit;

    public Student upload(String studentId, String kind, MultipartFile file) {
        var actor = current.get();
        Student s = guard.manageableStudent(actor, studentId);
        String name = storage.saveImage(file);
        if ("signature".equals(kind)) s.setSignatureFile(name); else s.setPhotoFile(name);
        s = students.save(s);
        audit.log(actor, "UPLOAD_" + kind.toUpperCase(), "Student", s.getId(), name);
        return s;
    }
}
