package com.example.games.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal;
public record GameRequest(@NotBlank String title,@NotBlank String genre,@NotNull @Positive BigDecimal price,String description){}
