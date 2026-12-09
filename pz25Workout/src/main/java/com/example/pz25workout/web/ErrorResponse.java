package com.example.pz25workout.web;

import java.util.List;

public record ErrorResponse(
        int status,
        String error,
        String message,
        List<String> details
) {
}
