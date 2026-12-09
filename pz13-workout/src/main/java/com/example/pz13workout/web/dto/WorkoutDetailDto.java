package com.example.pz13workout.web.dto;

public record WorkoutDetailDto(
        Long id,
        String title,
        String category,
        int durationMinutes,
        double distanceKm,
        String notes
) {}