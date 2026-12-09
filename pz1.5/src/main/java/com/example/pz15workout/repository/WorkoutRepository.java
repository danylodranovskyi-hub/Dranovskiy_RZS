package com.example.pz15workout.repository;

import com.example.pz15workout.domain.Workout;

import java.util.List;
import java.util.Optional;

public interface WorkoutRepository {

    List<Workout> findAll();

    Optional<Workout> findById(Long id);

    Workout save(Workout entity);

    boolean deleteById(Long id);
}
