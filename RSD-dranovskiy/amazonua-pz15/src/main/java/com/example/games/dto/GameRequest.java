package com.example.games.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record GameRequest(
        @NotBlank String title,
        @NotBlank String genre,
        @NotNull @Positive BigDecimal price,
        String description
) {}
