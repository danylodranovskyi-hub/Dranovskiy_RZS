package com.example.pz25workout.web.dto;

public record WorkoutDetailDto(
        Long id,
        String title,
        String category,
        int durationMinutes,
        double distanceKm,
        String notes
) {
}
