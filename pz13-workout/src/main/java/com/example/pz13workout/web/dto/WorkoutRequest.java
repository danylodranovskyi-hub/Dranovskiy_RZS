package com.example.pz13workout.web.dto;

public record WorkoutRequest(
        String title,
        String category,
        int durationMinutes,
        double distanceKm,
        String notes
) {}