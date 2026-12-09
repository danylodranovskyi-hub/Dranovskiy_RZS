package com.example.pz15workout.config;

import com.example.pz15workout.domain.Workout;
import com.example.pz15workout.repository.WorkoutRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WorkoutSeeder {

    @Bean
    ApplicationRunner seedWorkouts(WorkoutRepository workoutRepository) {
        return args -> {
            if (!workoutRepository.findAll().isEmpty()) {
                return;
            }
            workoutRepository.save(new Workout(null, "Morning Run", "Cardio", 35, 5.2,
                    "Easy pace along the river"));
            workoutRepository.save(new Workout(null, "Full Body Strength", "Strength", 60, 0.0,
                    "Squats, push-ups and rows"));
            workoutRepository.save(new Workout(null, "Interval Ride", "Cardio", 50, 14.5,
                    "Five hard intervals with recovery"));
            workoutRepository.save(new Workout(null, "Evening Mobility", "Mobility", 25, 0.0,
                    "Stretching and breathing exercises"));
        };
    }
}
