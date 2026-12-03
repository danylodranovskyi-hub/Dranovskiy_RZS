package com.example.games.mongo;
import jakarta.validation.constraints.NotBlank;
public record CommentRequest(@NotBlank String author, @NotBlank String text) {}
