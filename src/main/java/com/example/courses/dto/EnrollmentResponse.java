package com.example.courses.dto;

import java.time.LocalDate;

public record EnrollmentResponse(
        Long id,
        Long courseId,
        String courseTitle,
        Long studentId,
        String studentName,
        LocalDate enrolledOn,
        int progress) {
}
