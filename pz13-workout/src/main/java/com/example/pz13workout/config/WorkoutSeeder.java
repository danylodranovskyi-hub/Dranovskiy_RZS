package com.example.pz13workout.config;

import com.example.pz13workout.domain.Workout;
import com.example.pz13workout.repository.WorkoutRepository;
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
            workoutRepository.save(new Workout(null, "Ранковий біг", "Cardio", 35, 5.2, "Рівний темп у парку"));
            workoutRepository.save(new Workout(null, "База у залі", "Strength", 60, 0.0, "Жим, присідання, тяга"));
            workoutRepository.save(new Workout(null, "Велопрогулянка", "Cardio", 50, 14.5, "Легка заминка"));
            workoutRepository.save(new Workout(null, "Мобільність і спина", "Mobility", 25, 0.0, "Розтяжка після навантажень"));
        };
    }
}