package com.smartcampus.feature.people.service;

import com.smartcampus.common.*;
import com.smartcampus.common.exception.ApiException;
import com.smartcampus.model.StaffProfile;
import com.smartcampus.repository.StaffProfileRepository;
import com.smartcampus.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class UploadStaffSignatureService {
    private final CurrentUser current;
    private final StaffProfileRepository staff;
    private final FileStorageService storage;
    private final AuditService audit;

    /** Staff/HOD upload their own signature (used on ID cards). */
    public StaffProfile upload(MultipartFile file) {
        var u = current.get();
        StaffProfile p = staff.findByUserId(u.getId()).orElseThrow(() -> ApiException.notFound("Staff profile not found"));
        p.setSignatureFile(storage.saveImage(file));
        audit.log(u, "UPLOAD_SIGNATURE", "StaffProfile", p.getId(), null);
        return staff.save(p);
    }
}
