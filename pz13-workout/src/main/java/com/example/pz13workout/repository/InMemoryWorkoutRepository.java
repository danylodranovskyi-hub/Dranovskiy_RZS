package com.example.pz13workout.repository;

import com.example.pz13workout.domain.Workout;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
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
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Workout> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Workout save(Workout entity) {
        if (entity.getId() == null) {
            long nextId = idGenerator.incrementAndGet();
            entity.setId(nextId);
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