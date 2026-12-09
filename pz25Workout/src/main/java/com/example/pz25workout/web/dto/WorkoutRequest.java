package com.example.pz25workout.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record WorkoutRequest(

        @NotBlank(message = "title must not be blank")
        @Size(max = 120, message = "title must be at most 120 characters")
        String title,

        @NotBlank(message = "category must not be blank")
        @Size(max = 60, message = "category must be at most 60 characters")
        String category,

        @NotNull(message = "durationMinutes is required")
        @Positive(message = "durationMinutes must be greater than zero")
        Integer durationMinutes,

        @NotNull(message = "distanceKm is required")
        @PositiveOrZero(message = "distanceKm must be zero or greater")
        Double distanceKm,

        @Size(max = 1000, message = "notes must be at most 1000 characters")
        String notes
) {
}
