package com.example.courses.dto;

import jakarta.validation.constraints.NotNull;

public record EnrollmentRequest(
        @NotNull(message = "courseId is required") Long courseId,
        @NotNull(message = "studentId is required") Long studentId) {
}
