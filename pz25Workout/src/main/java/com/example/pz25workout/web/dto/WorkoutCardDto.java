package com.example.pz25workout.web.dto;

public record WorkoutCardDto(
        Long id,
        String title,
        String category,
        int durationMinutes
) {
}
