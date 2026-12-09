package com.example.pz25workout.repository;

import com.example.pz25workout.domain.Workout;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Primary
@Profile("!inmemory")
public class JpaWorkoutRepositoryAdapter implements WorkoutRepository {

    private final WorkoutJpaRepository jpa;

    public JpaWorkoutRepositoryAdapter(WorkoutJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Workout> findAll() {
        return jpa.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Override
    public Page<Workout> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<Workout> findByCategoryContainingIgnoreCase(String category, Pageable pageable) {
        return jpa.findByCategoryContainingIgnoreCase(category, pageable);
    }

    @Override
    public List<Workout> searchFullText(String q) {
        return jpa.searchFullText(q);
    }

    @Override
    public Optional<Workout> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Workout save(Workout entity) {
        return jpa.save(entity);
    }

    @Override
    public boolean deleteById(Long id) {
        if (!jpa.existsById(id)) {
            return false;
        }
        jpa.deleteById(id);
        return true;
    }
}
