package com.example.courses.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ProgressRequest(
        @NotNull(message = "progress is required") @Min(value = 0, message = "progress must be at least 0") @Max(value = 100, message = "progress must be at most 100") Integer progress) {
}
