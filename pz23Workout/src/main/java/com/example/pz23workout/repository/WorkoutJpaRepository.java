package com.example.pz23workout.repository;

import com.example.pz23workout.domain.Workout;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutJpaRepository extends JpaRepository<Workout, Long> {

    Page<Workout> findByCategoryContainingIgnoreCase(String category, Pageable pageable);
}
