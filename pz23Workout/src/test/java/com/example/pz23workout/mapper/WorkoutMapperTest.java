package com.example.pz23workout.mapper;

import com.example.pz23workout.domain.Workout;
import com.example.pz23workout.web.dto.WorkoutCardDto;
import com.example.pz23workout.web.dto.WorkoutDetailDto;
import com.example.pz23workout.web.dto.WorkoutRequest;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class WorkoutMapperTest {

    private final WorkoutMapper workoutMapper = new WorkoutMapper();

    @Test
    void toCardDto_mapsCardFields() {
        Workout workout = new Workout(1L, "Morning Run", "Cardio", 30, 5.0, "Easy");

        WorkoutCardDto result = workoutMapper.toCardDto(workout);

        assertThat(result).isEqualTo(new WorkoutCardDto(1L, "Morning Run", "Cardio", 30));
    }

    @Test
    void toDetailDto_mapsAllFields() {
        Workout workout = new Workout(1L, "Morning Run", "Cardio", 30, 5.0, "Easy");

        WorkoutDetailDto result = workoutMapper.toDetailDto(workout);

        assertThat(result).isEqualTo(new WorkoutDetailDto(1L, "Morning Run", "Cardio", 30, 5.0, "Easy"));
    }

    @Test
    void toEntity_mapsRequestAndLeavesIdNull() {
        WorkoutRequest request = new WorkoutRequest("Swimming", "Cardio", 40, 1.5, "Pool");

        Workout result = workoutMapper.toEntity(request);

        assertThat(result.getId()).isNull();
        assertThat(result.getTitle()).isEqualTo("Swimming");
        assertThat(result.getCategory()).isEqualTo("Cardio");
        assertThat(result.getDurationMinutes()).isEqualTo(40);
        assertThat(result.getDistanceKm()).isEqualTo(1.5);
        assertThat(result.getNotes()).isEqualTo("Pool");
    }

    @Test
    void applyRequest_overwritesAllFields() {
        Workout workout = new Workout(1L, "Old title", "Old category", 1, 0.0, "Old notes");
        WorkoutRequest request = new WorkoutRequest("Evening Ride", "Cardio", 60, 20.0, "Updated");

        workoutMapper.applyRequest(workout, request);

        assertThat(workout.getId()).isEqualTo(1L);
        assertThat(workout.getTitle()).isEqualTo("Evening Ride");
        assertThat(workout.getCategory()).isEqualTo("Cardio");
        assertThat(workout.getDurationMinutes()).isEqualTo(60);
        assertThat(workout.getDistanceKm()).isEqualTo(20.0);
        assertThat(workout.getNotes()).isEqualTo("Updated");
    }
}
