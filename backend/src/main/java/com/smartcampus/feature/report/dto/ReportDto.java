package com.smartcampus.feature.report.dto;

public final class ReportDto {
    private ReportDto() {}
    public record DepartmentStat(String departmentId, String name, String code, long students, long staff, long classes) {}
    public record ClassStat(String classId, String name, String tutorName, long students, double avgAttendance) {}
}
