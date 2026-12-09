package com.example.pz26workout.repository;

import com.example.pz26workout.domain.WorkoutComment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface WorkoutCommentRepository extends MongoRepository<WorkoutComment, String> {

    List<WorkoutComment> findByWorkoutIdOrderByCreatedAtDesc(Long workoutId);
}
