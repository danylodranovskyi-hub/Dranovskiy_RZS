package com.example.pz26workout.web.dto;

import java.math.BigDecimal;

public record WorkoutSpeedDto(
        Long id,
        String title,
        String category,
        BigDecimal speedKmh
) {
}
