package com.example.pz26workout.web.dto;

public record WorkoutCardDto(
        Long id,
        String title,
        String category,
        int durationMinutes
) {
}
