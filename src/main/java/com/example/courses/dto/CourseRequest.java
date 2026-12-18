package com.example.courses.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CourseRequest(
        @NotBlank(message = "title is required") String title,
        @NotNull(message = "hours is required") @Min(value = 1, message = "hours must be at least 1") @Max(value = 200, message = "hours must be at most 200") Integer hours,
        @NotNull(message = "price is required") @Min(value = 0, message = "price must be 0 or more") Integer price,
        @NotNull(message = "instructorId is required") Long instructorId) {
}
