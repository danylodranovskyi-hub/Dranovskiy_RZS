package com.example.pz26workout.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WorkoutCommentRequest(

        @NotBlank(message = "author must not be blank")
        @Size(max = 120, message = "author must be at most 120 characters")
        String author,

        @NotBlank(message = "text must not be blank")
        @Size(max = 1000, message = "text must be at most 1000 characters")
        String text
) {
}
