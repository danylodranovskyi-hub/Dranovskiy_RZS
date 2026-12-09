package com.example.pz23workout.repository;

import com.example.pz23workout.domain.Workout;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryWorkoutRepositoryTest {

    private final InMemoryWorkoutRepository repository = new InMemoryWorkoutRepository();

    @Test
    void save_whenIdIsNull_assignsSequentialIds() {
        Workout first = repository.save(new Workout(null, "First", "Cardio", 10, 1.0, null));
        Workout second = repository.save(new Workout(null, "Second", "Strength", 20, 0.0, null));

        assertThat(first.getId()).isEqualTo(1L);
        assertThat(second.getId()).isEqualTo(2L);
    }

    @Test
    void save_whenIdIsPresent_updatesExistingEntity() {
        Workout saved = repository.save(new Workout(null, "First", "Cardio", 10, 1.0, null));

        saved.setTitle("Updated");
        repository.save(saved);

        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(Workout::getTitle)
                .isEqualTo("Updated");
        assertThat(repository.findAll()).hasSize(1);
    }

    @Test
    void findById_whenMissing_returnsEmptyOptional() {
        assertThat(repository.findById(999L)).isEmpty();
    }

    @Test
    void findAll_returnsEntitiesSortedById() {
        repository.save(new Workout(null, "First", "Cardio", 10, 1.0, null));
        repository.save(new Workout(null, "Second", "Strength", 20, 0.0, null));

        assertThat(repository.findAll())
                .extracting(Workout::getId)
                .containsExactly(1L, 2L);
    }

    @Test
    void deleteById_whenPresent_removesEntityAndReturnsTrue() {
        Workout saved = repository.save(new Workout(null, "First", "Cardio", 10, 1.0, null));

        boolean deleted = repository.deleteById(saved.getId());

        assertThat(deleted).isTrue();
        assertThat(repository.findById(saved.getId())).isEmpty();
    }

    @Test
    void deleteById_whenMissing_returnsFalse() {
        assertThat(repository.deleteById(999L)).isFalse();
    }
}
