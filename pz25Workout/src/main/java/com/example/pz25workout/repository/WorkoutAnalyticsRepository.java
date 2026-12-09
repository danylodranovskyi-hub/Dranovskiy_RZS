package com.example.pz25workout.repository;

import com.example.pz25workout.domain.Workout;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

@org.springframework.stereotype.Repository
@Profile("!inmemory")
public interface WorkoutAnalyticsRepository extends Repository<Workout, Long> {

    @Query(value = """
            SELECT id, title, category, "speedKmh"
            FROM workout_speed_view
            ORDER BY "speedKmh" DESC
            """, nativeQuery = true)
    List<Object[]> findSpeedRows();

    @Query(value = "SELECT count_workouts_by_category(:category)", nativeQuery = true)
    Long countByCategory(@Param("category") String category);
}
