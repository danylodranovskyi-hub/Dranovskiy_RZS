package com.example.games.dto;

import java.math.BigDecimal;

public record GameResponse(
        Long id,
        String title,
        String genre,
        BigDecimal price,
        String description
) {}
