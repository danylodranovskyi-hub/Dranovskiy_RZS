package com.example.pz25workout.repository;

import com.example.pz25workout.domain.Workout;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WorkoutJpaRepository extends JpaRepository<Workout, Long> {

    Page<Workout> findByCategoryContainingIgnoreCase(String category, Pageable pageable);

    @Query(value = """
            SELECT * FROM workouts
            WHERE search_vector @@ plainto_tsquery('simple', :q)
            ORDER BY ts_rank(search_vector, plainto_tsquery('simple', :q)) DESC, id
            """, nativeQuery = true)
    List<Workout> searchFullText(@Param("q") String q);
}
