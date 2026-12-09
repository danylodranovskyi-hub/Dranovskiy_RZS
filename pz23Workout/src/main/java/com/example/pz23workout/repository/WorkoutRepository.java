package com.example.pz23workout.repository;

import com.example.pz23workout.domain.Workout;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface WorkoutRepository {

    List<Workout> findAll();

    Page<Workout> findAll(Pageable pageable);

    Page<Workout> findByCategoryContainingIgnoreCase(String category, Pageable pageable);

    Optional<Workout> findById(Long id);

    Workout save(Workout entity);

    boolean deleteById(Long id);
}
