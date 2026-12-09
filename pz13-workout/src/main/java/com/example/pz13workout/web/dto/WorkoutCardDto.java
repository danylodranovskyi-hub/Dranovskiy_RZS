package com.example.pz13workout.web.dto;

public record WorkoutCardDto(
        Long id,
        String title,
        String category,
        int durationMinutes
) {}