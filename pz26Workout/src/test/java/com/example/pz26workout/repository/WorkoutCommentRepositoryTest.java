package com.example.pz26workout.repository;

import com.example.pz26workout.domain.WorkoutComment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest
@Testcontainers
@TestMethodOrder(MethodOrderer.Random.class)
class WorkoutCommentRepositoryTest {

    @Container
    @ServiceConnection
    static final MongoDBContainer MONGO = new MongoDBContainer("mongo:7");

    @Autowired
    private WorkoutCommentRepository repository;

    @BeforeEach
    void cleanCollection() {
        repository.deleteAll();
    }

    @Test
    void mongoRepositoryProvidesFullCrud() {
        WorkoutComment comment = new WorkoutComment(
                null, 1L, "Danila", "Great workout", Instant.now());
        WorkoutComment saved = repository.save(comment);

        assertThat(saved.getId()).isNotBlank();
        assertThat(repository.findById(saved.getId())).isPresent();

        saved.setText("Updated text");
        repository.save(saved);
        assertThat(repository.findById(saved.getId()))
                .hasValueSatisfying(found -> assertThat(found.getText()).isEqualTo("Updated text"));

        repository.delete(saved);
        assertThat(repository.findById(saved.getId())).isEmpty();
    }

    @Test
    void findByWorkoutIdOrderByCreatedAtDesc_returnsOnlyMatchingWorkoutSortedNewestFirst() {
        Instant older = Instant.now().minusSeconds(60);
        Instant newer = Instant.now();

        repository.save(new WorkoutComment(null, 1L, "A", "old", older));
        repository.save(new WorkoutComment(null, 1L, "B", "new", newer));
        repository.save(new WorkoutComment(null, 2L, "C", "other workout", newer.plusSeconds(30)));

        List<WorkoutComment> result = repository.findByWorkoutIdOrderByCreatedAtDesc(1L);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(WorkoutComment::getText).containsExactly("new", "old");
        assertThat(result).extracting(WorkoutComment::getWorkoutId).containsOnly(1L);
    }

    @Test
    void documentCanStoreFlexibleFieldsAndStillUseMongoId() {
        WorkoutComment saved = repository.save(new WorkoutComment(
                null, 42L, "Reviewer", "Free-form note", Instant.parse("2026-12-01T10:15:30Z")));

        assertThat(saved.getId()).isNotBlank();
        assertThat(repository.findById(saved.getId()))
                .hasValueSatisfying(found -> {
                    assertThat(found.getWorkoutId()).isEqualTo(42L);
                    assertThat(found.getAuthor()).isEqualTo("Reviewer");
                    assertThat(found.getCreatedAt()).isEqualTo(Instant.parse("2026-12-01T10:15:30Z"));
                });
    }
}
