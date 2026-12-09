package com.example.pz25workout.repository;

import com.example.pz25workout.domain.Workout;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class WorkoutRepositoryDataJpaTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:16-alpine");

    @Autowired
    private WorkoutJpaRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAllInBatch();
        entityManager.flush();
    }

    @Test
    void page_returnsRequestedSizeAndMetadata() {
        for (int i = 1; i <= 25; i++) {
            repository.save(workout("Workout %02d".formatted(i), "Cardio", 30, "note " + i));
        }
        entityManager.flush();

        Page<Workout> firstPage = repository.findAll(
                PageRequest.of(0, 10, Sort.by("title").ascending()));

        assertThat(firstPage.getContent()).hasSize(10);
        assertThat(firstPage.getTotalElements()).isEqualTo(25);
        assertThat(firstPage.getTotalPages()).isEqualTo(3);
        assertThat(firstPage.getNumber()).isZero();
        assertThat(firstPage.getContent())
                .extracting(Workout::getTitle)
                .containsExactly(
                        "Workout 01", "Workout 02", "Workout 03", "Workout 04", "Workout 05",
                        "Workout 06", "Workout 07", "Workout 08", "Workout 09", "Workout 10");

        Page<Workout> secondPage = repository.findAll(
                PageRequest.of(1, 10, Sort.by("title").ascending()));

        assertThat(secondPage.getNumber()).isEqualTo(1);
        assertThat(secondPage.getContent()).hasSize(10);
        assertThat(secondPage.getTotalElements()).isEqualTo(25);
    }

    @Test
    void search_findsByWordNotSubstring() {
        repository.save(workout("Morning Run", "Cardio", 35, "steady pace"));
        repository.save(workout("Morningstar", "Strength", 45, "not the same token"));
        entityManager.flush();

        List<Workout> results = repository.searchFullText("morning run");

        assertThat(results)
                .extracting(Workout::getTitle)
                .containsExactly("Morning Run");
    }

    @Test
    void search_multipleWordsNarrowResults() {
        repository.save(workout("Morning Run", "Cardio", 35, "steady pace"));
        repository.save(workout("Morning Warmup", "Mobility", 15, "stretch"));
        repository.save(workout("Evening Run", "Cardio", 30, "intervals"));
        entityManager.flush();

        assertThat(repository.searchFullText("morning"))
                .extracting(Workout::getTitle)
                .containsExactlyInAnyOrder("Morning Run", "Morning Warmup");

        assertThat(repository.searchFullText("morning run"))
                .extracting(Workout::getTitle)
                .containsExactly("Morning Run");
    }

    @Test
    void search_ordersByRelevance() {
        repository.save(workout("Cardio", "Strength", 45, "steady pace"));
        repository.save(workout("Morning Warmup", "Strength", 15, "Cardio cardio"));
        entityManager.flush();

        List<Workout> results = repository.searchFullText("cardio");

        assertThat(results).hasSize(2);
        assertThat(results.getFirst().getTitle()).isEqualTo("Cardio");
    }

    @Test
    void filter_usesDerivedQueryWithPagination() {
        repository.save(workout("Morning Run", "Cardio", 35, "run"));
        repository.save(workout("Cardio Session", "Cardio", 45, "steady"));
        repository.save(workout("Strength Session", "Strength", 50, "squats"));
        entityManager.flush();

        Page<Workout> page = repository.findByCategoryContainingIgnoreCase(
                "car", PageRequest.of(0, 10, Sort.by("title").ascending()));

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent())
                .extracting(Workout::getCategory)
                .containsOnly("Cardio");
    }

    private Workout workout(String title, String category, int durationMinutes, String notes) {
        return new Workout(null, title, category, durationMinutes, 0.0, notes);
    }
}
