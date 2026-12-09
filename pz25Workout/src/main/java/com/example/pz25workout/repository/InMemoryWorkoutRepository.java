package com.example.pz25workout.repository;

import com.example.pz25workout.domain.Workout;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("inmemory")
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
    public Page<Workout> findAll(Pageable pageable) {
        return toPage(findAll(), pageable);
    }

    @Override
    public Page<Workout> findByCategoryContainingIgnoreCase(String category, Pageable pageable) {
        String needle = category == null ? "" : category.toLowerCase(Locale.ROOT);
        List<Workout> filtered = storage.values().stream()
                .filter(workout -> workout.getCategory() != null
                        && workout.getCategory().toLowerCase(Locale.ROOT).contains(needle))
                .toList();
        return toPage(filtered, pageable);
    }

    @Override
    public List<Workout> searchFullText(String q) {
        String query = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) {
            return List.of();
        }
        List<String> words = List.of(query.split("\\s+"));
        return storage.values().stream()
                .filter(workout -> {
                    String text = (workout.getTitle() + " " + workout.getCategory() + " " + workout.getNotes())
                            .toLowerCase(Locale.ROOT);
                    return words.stream().allMatch(text::contains);
                })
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

    private Page<Workout> toPage(List<Workout> source, Pageable pageable) {
        List<Workout> sorted = source.stream()
                .sorted(comparator(pageable.getSort()))
                .toList();
        int total = sorted.size();
        int start = (int) Math.min(pageable.getOffset(), total);
        int end = Math.min(start + pageable.getPageSize(), total);
        return new PageImpl<>(sorted.subList(start, end), pageable, total);
    }

    private Comparator<Workout> comparator(Sort sort) {
        Comparator<Workout> result = null;
        for (Sort.Order order : sort) {
            Comparator<Workout> propertyComparator = propertyComparator(order.getProperty());
            if (propertyComparator == null) {
                continue;
            }
            if (order.isDescending()) {
                propertyComparator = propertyComparator.reversed();
            }
            result = result == null ? propertyComparator : result.thenComparing(propertyComparator);
        }
        Comparator<Workout> idComparator = Comparator.comparing(Workout::getId,
                Comparator.nullsLast(Long::compareTo));
        return result == null ? idComparator : result.thenComparing(idComparator);
    }

    private Comparator<Workout> propertyComparator(String property) {
        return switch (property) {
            case "id" -> Comparator.comparing(Workout::getId, Comparator.nullsLast(Long::compareTo));
            case "title" -> Comparator.comparing(Workout::getTitle,
                    Comparator.nullsLast(String::compareToIgnoreCase));
            case "category" -> Comparator.comparing(Workout::getCategory,
                    Comparator.nullsLast(String::compareToIgnoreCase));
            case "durationMinutes" -> Comparator.comparingInt(Workout::getDurationMinutes);
            case "distanceKm" -> Comparator.comparingDouble(Workout::getDistanceKm);
            case "notes" -> Comparator.comparing(Workout::getNotes,
                    Comparator.nullsLast(String::compareToIgnoreCase));
            default -> null;
        };
    }
}
