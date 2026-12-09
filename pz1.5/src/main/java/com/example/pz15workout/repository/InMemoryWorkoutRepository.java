package com.example.pz15workout.repository;

import com.example.pz15workout.domain.Workout;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryWorkoutRepository implements WorkoutRepository {

    private final ConcurrentHashMap<Long, Workout> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    @Override
    public List<Workout> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(Workout::getId))
                .toList();
    }

    @Override
    public Optional<Workout> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Workout save(Workout entity) {
        if (entity.getId() == null) {
            entity.setId(idGenerator.incrementAndGet());
        } else {
            idGenerator.accumulateAndGet(entity.getId(), Math::max);
        }
        storage.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
