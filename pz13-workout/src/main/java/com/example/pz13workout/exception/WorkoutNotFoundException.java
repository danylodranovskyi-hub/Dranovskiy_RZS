package com.example.pz13workout.exception;

public class WorkoutNotFoundException extends RuntimeException {

    public WorkoutNotFoundException(Long id) {
        super("Тренування з id=" + id + " не знайдено");
    }
}