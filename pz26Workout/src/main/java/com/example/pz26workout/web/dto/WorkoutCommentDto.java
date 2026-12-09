package com.example.pz26workout.web.dto;

import java.time.Instant;

public record WorkoutCommentDto(
        String id,
        Long workoutId,
        String author,
        String text,
        Instant createdAt
) {
}
