package com.example.pz23workout.web.dto;

public record WorkoutCardDto(
        Long id,
        String title,
        String category,
        int durationMinutes
) {
}
