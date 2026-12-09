package com.example.pz15workout.web.dto;

public record WorkoutCardDto(
        Long id,
        String title,
        String category,
        int durationMinutes
) {
}
