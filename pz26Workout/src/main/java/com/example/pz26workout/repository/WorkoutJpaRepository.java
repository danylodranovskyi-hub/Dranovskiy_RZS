package com.example.pz26workout.repository;

import com.example.pz26workout.domain.Workout;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutJpaRepository extends JpaRepository<Workout, Long> {

    Page<Workout> findByCategoryContainingIgnoreCase(String category, Pageable pageable);
}
