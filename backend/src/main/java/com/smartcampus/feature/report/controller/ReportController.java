package com.smartcampus.feature.report.controller;

import com.smartcampus.feature.report.dto.ReportDto.*;
import com.smartcampus.feature.report.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.YearMonth;
import java.util.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReportController {
    private static final MediaType XLSX = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    private final ReportService reports;
    private final ExportService export;

    @GetMapping("/reports/college") public List<DepartmentStat> college() { return reports.college(); }
    @GetMapping("/reports/department/{id}") public List<ClassStat> department(@PathVariable String id) { return reports.department(id); }

    @GetMapping("/export/students.xlsx")
    public ResponseEntity<byte[]> students(@RequestParam String classId) { return file(export.studentsXlsx(classId), XLSX, "students.xlsx"); }

    @GetMapping("/export/attendance.xlsx")
    public ResponseEntity<byte[]> attendanceX(@RequestParam String classId, @RequestParam String month) { return file(export.attendanceXlsx(classId, YearMonth.parse(month)), XLSX, "attendance.xlsx"); }

    @GetMapping("/export/attendance.pdf")
    public ResponseEntity<byte[]> attendanceP(@RequestParam String classId, @RequestParam String month) { return file(export.attendancePdf(classId, YearMonth.parse(month)), MediaType.APPLICATION_PDF, "attendance.pdf"); }

    @PostMapping("/import/students")
    public Map<String, Object> importStudents(@RequestParam String classId, @RequestParam MultipartFile file) { return export.importStudents(classId, file); }

    private ResponseEntity<byte[]> file(byte[] b, MediaType t, String name) {
        return ResponseEntity.ok().contentType(t).header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + name).body(b);
    }
}
