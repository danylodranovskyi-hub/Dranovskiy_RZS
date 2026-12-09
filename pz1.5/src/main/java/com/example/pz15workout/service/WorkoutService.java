package com.example.pz15workout.service;

import com.example.pz15workout.domain.Workout;
import com.example.pz15workout.exception.WorkoutNotFoundException;
import com.example.pz15workout.mapper.WorkoutMapper;
import com.example.pz15workout.repository.WorkoutRepository;
import com.example.pz15workout.web.dto.WorkoutCardDto;
import com.example.pz15workout.web.dto.WorkoutDetailDto;
import com.example.pz15workout.web.dto.WorkoutRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final WorkoutMapper workoutMapper;

    public WorkoutService(WorkoutRepository workoutRepository, WorkoutMapper workoutMapper) {
        this.workoutRepository = workoutRepository;
        this.workoutMapper = workoutMapper;
    }

    public List<WorkoutCardDto> getAll() {
        return workoutRepository.findAll().stream()
                .map(workoutMapper::toCardDto)
                .toList();
    }

    public WorkoutDetailDto getById(Long id) {
        Workout workout = workoutRepository.findById(id)
                .orElseThrow(() -> new WorkoutNotFoundException(id));
        return workoutMapper.toDetailDto(workout);
    }

    public WorkoutDetailDto create(WorkoutRequest request) {
        Workout workout = workoutMapper.toEntity(request);
        workout.setId(null);
        Workout saved = workoutRepository.save(workout);
        return workoutMapper.toDetailDto(saved);
    }

    public WorkoutDetailDto update(Long id, WorkoutRequest request) {
        Workout existing = workoutRepository.findById(id)
                .orElseThrow(() -> new WorkoutNotFoundException(id));
        workoutMapper.applyRequest(existing, request);
        Workout updated = workoutRepository.save(existing);
        return workoutMapper.toDetailDto(updated);
    }

    public void delete(Long id) {
        boolean deleted = workoutRepository.deleteById(id);
        if (!deleted) {
            throw new WorkoutNotFoundException(id);
        }
    }
}
