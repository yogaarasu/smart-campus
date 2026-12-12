package com.smartcampus.feature.exam.service;

public final class GradeCalculator {
    private GradeCalculator() {}

    public static String grade(double percentage, boolean passed) {
        if (!passed) return "RA";
        if (percentage >= 90) return "O";
        if (percentage >= 80) return "A+";
        if (percentage >= 70) return "A";
        if (percentage >= 60) return "B+";
        if (percentage >= 50) return "B";
        return "C";
    }
}
