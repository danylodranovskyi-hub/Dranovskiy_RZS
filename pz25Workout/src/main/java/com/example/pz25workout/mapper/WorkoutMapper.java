package com.example.pz25workout.mapper;

import com.example.pz25workout.domain.Workout;
import com.example.pz25workout.web.dto.WorkoutCardDto;
import com.example.pz25workout.web.dto.WorkoutDetailDto;
import com.example.pz25workout.web.dto.WorkoutRequest;
import org.springframework.stereotype.Component;

@Component
public class WorkoutMapper {

    public WorkoutCardDto toCardDto(Workout workout) {
        return new WorkoutCardDto(
                workout.getId(),
                workout.getTitle(),
                workout.getCategory(),
                workout.getDurationMinutes()
        );
    }

    public WorkoutDetailDto toDetailDto(Workout workout) {
        return new WorkoutDetailDto(
                workout.getId(),
                workout.getTitle(),
                workout.getCategory(),
                workout.getDurationMinutes(),
                workout.getDistanceKm(),
                workout.getNotes()
        );
    }

    public Workout toEntity(WorkoutRequest request) {
        Workout workout = new Workout();
        applyRequest(workout, request);
        return workout;
    }

    public void applyRequest(Workout workout, WorkoutRequest request) {
        workout.setTitle(request.title());
        workout.setCategory(request.category());
        workout.setDurationMinutes(request.durationMinutes());
        workout.setDistanceKm(request.distanceKm());
        workout.setNotes(request.notes());
    }
}
