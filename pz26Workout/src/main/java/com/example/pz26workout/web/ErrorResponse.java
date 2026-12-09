package com.example.pz26workout.web;

import java.util.List;

public record ErrorResponse(
        int status,
        String error,
        String message,
        List<String> details
) {
}
