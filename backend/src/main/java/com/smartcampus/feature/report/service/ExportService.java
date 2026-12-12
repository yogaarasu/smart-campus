package com.smartcampus.feature.report.service;

import com.smartcampus.common.exception.ApiException;
import com.smartcampus.common.PasswordRules;
import com.smartcampus.feature.attendance.dto.AttendanceDto.StudentSummary;
import com.smartcampus.feature.attendance.service.AttendanceReportService;
import com.smartcampus.feature.document.PdfRenderer;
import com.smartcampus.feature.people.dto.PeopleDto.StudentRequest;
import com.smartcampus.feature.people.service.CreateStudentService;
import com.smartcampus.model.Student;
import com.smartcampus.repository.StudentRepository;
import com.smartcampus.security.*;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.time.YearMonth;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ExportService {
    private static final int MAX_IMPORT_ROWS = 500;
    private final CurrentUser current;
    private final AccessGuard guard;
    private final StudentRepository students;
    private final AttendanceReportService attendance;
    private final CreateStudentService createStudent;
    private final PdfRenderer pdf;

    public byte[] studentsXlsx(String classId) {
        guard.manageableClass(current.get(), classId);
        List<Student> list = students.findByClassId(classId);
        return workbook("Students", List.of("Reg No", "Name", "Email", "Phone", "Parent"),
                list.stream().map(s -> List.of(n(s.getRegistrationNumber()), n(s.getName()), n(s.getEmail()), n(s.getPhone()), n(s.getParentName()))).toList());
    }

    public byte[] attendanceXlsx(String classId, YearMonth month) {
        return workbook("Attendance " + month, List.of("Reg No", "Name", "Attended", "Total", "Percentage"), attendanceRows(classId, month));
    }

    public byte[] attendancePdf(String classId, YearMonth month) {
        return pdf.table("Attendance report " + month, List.of("Reg No", "Name", "Attended", "Total", "%"), attendanceRows(classId, month));
    }

    /** Excel columns: RegNo | Name | Email | Phone | Password. Returns row-level errors; valid rows are saved. */
    public Map<String, Object> importStudents(String classId, MultipartFile file) {
        guard.manageableClass(current.get(), classId);
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (!name.endsWith(".xlsx")) throw ApiException.badRequest("Upload an .xlsx file");
        int created = 0;
        List<String> errors = new ArrayList<>();
        try (Workbook wb = new XSSFWorkbook(file.getInputStream())) {
            Sheet sh = wb.getSheetAt(0);
            if (sh.getLastRowNum() > MAX_IMPORT_ROWS) throw ApiException.badRequest("Maximum " + MAX_IMPORT_ROWS + " rows per import");
            DataFormatter fmt = new DataFormatter();
            for (int i = 1; i <= sh.getLastRowNum(); i++) {
                Row r = sh.getRow(i);
                if (r == null) continue;
                String reg = fmt.formatCellValue(r.getCell(0)).trim(), nm = fmt.formatCellValue(r.getCell(1)).trim(),
                        email = fmt.formatCellValue(r.getCell(2)).trim(), phone = fmt.formatCellValue(r.getCell(3)).trim(),
                        pw = fmt.formatCellValue(r.getCell(4)).trim();
                try {
                    if (!reg.matches("^[A-Za-z0-9]{4,30}$") || nm.isEmpty() || !pw.matches(PasswordRules.PATTERN)) throw ApiException.badRequest("Invalid values");
                    createStudent.create(new StudentRequest(classId, reg, nm, email.isEmpty() ? null : email, phone, null, null, null, null, pw));
                    created++;
                } catch (Exception e) {
                    errors.add("Row " + (i + 1) + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw ApiException.badRequest("Could not read the Excel file");
        }
        return Map.of("created", created, "errors", errors);
    }

    private List<List<String>> attendanceRows(String classId, YearMonth month) {
        return attendance.classMonthly(classId, month).stream()
                .map((StudentSummary s) -> List.of(s.registrationNumber(), s.name(), String.valueOf(s.attended()), String.valueOf(s.total()), s.percentage() + "%")).toList();
    }

    private byte[] workbook(String sheet, List<String> headers, List<List<String>> rows) {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sh = wb.createSheet(sheet);
            Row h = sh.createRow(0);
            for (int i = 0; i < headers.size(); i++) h.createCell(i).setCellValue(headers.get(i));
            for (int r = 0; r < rows.size(); r++) {
                Row row = sh.createRow(r + 1);
                for (int c = 0; c < rows.get(r).size(); c++) row.createCell(c).setCellValue(safe(rows.get(r).get(c)));
            }
            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String n(String s) { return s == null ? "" : s; }

    /** Prevents spreadsheet formula injection from user-supplied text. */
    private static String safe(String s) {
        return !s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0 ? "'" + s : s;
    }
}
