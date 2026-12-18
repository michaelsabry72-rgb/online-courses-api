package com.example.courses.dto;

public record CourseResponse(
        Long id,
        String title,
        int hours,
        int price,
        Long instructorId,
        String instructorName,
        long enrolledStudents) {
}
