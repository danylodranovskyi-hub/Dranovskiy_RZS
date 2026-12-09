package com.example.pz26workout.exception;

public class WorkoutCommentNotFoundException extends RuntimeException {

    public WorkoutCommentNotFoundException(String id) {
        super("Workout comment not found with id: " + id);
    }
}
