package com.example.pz25workout.web;

import com.example.pz25workout.AbstractPostgresIntegrationTest;
import com.example.pz25workout.domain.Workout;
import com.example.pz25workout.repository.WorkoutRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WorkoutPaginationIntegrationTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private WorkoutRepository workoutRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("DELETE FROM workouts");
    }

    @Test
    void repositoryPaginationReturnsMetadataAndSortedContent() {
        createWorkouts(25);

        Page<Workout> firstPage = workoutRepository.findAll(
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

        Page<Workout> secondPage = workoutRepository.findAll(
                PageRequest.of(1, 10, Sort.by("title").ascending()));

        assertThat(secondPage.getNumber()).isEqualTo(1);
        assertThat(secondPage.getContent())
                .extracting(Workout::getTitle)
                .containsExactly(
                        "Workout 11", "Workout 12", "Workout 13", "Workout 14", "Workout 15",
                        "Workout 16", "Workout 17", "Workout 18", "Workout 19", "Workout 20");
    }

    @Test
    void repositoryFilterUsesDerivedQueryWithPagination() {
        createWorkout("Cardio one", "Cardio");
        createWorkout("Cardio two", "Cardio");
        createWorkout("Strength one", "Strength");

        Page<Workout> page = workoutRepository.findByCategoryContainingIgnoreCase(
                "card", PageRequest.of(0, 10, Sort.by("title").ascending()));

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).extracting(Workout::getCategory)
                .containsOnly("Cardio");
    }

    @Test
    void pageEndpointReturnsTwoDifferentPages() throws Exception {
        createWorkouts(25);

        mockMvc.perform(get("/api/workouts/page")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "title,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.content[0].title").value("Workout 01"))
                .andExpect(jsonPath("$.content[9].title").value("Workout 10"));

        mockMvc.perform(get("/api/workouts/page")
                        .param("page", "1")
                        .param("size", "10")
                        .param("sort", "title,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Workout 11"))
                .andExpect(jsonPath("$.content[9].title").value("Workout 20"));
    }

    @Test
    void pageEndpointFiltersByCategory() throws Exception {
        createWorkout("Cardio one", "Cardio");
        createWorkout("Cardio two", "Cardio");
        createWorkout("Strength one", "Strength");

        mockMvc.perform(get("/api/workouts/page")
                        .param("page", "0")
                        .param("size", "10")
                        .param("category", "card"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[*].category", everyItem(is("Cardio"))));
    }

    @Test
    void crudWorksAgainstPostgres() throws Exception {
        String createBody = """
                {
                  "title": "DB workout",
                  "category": "Cardio",
                  "durationMinutes": 45,
                  "distanceKm": 7.5,
                  "notes": "created via HTTP"
                }
                """;

        mockMvc.perform(post("/api/workouts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("DB workout"))
                .andExpect(jsonPath("$.category").value("Cardio"));

        Long id = workoutRepository.findAll().getFirst().getId();

        mockMvc.perform(get("/api/workouts/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("DB workout"))
                .andExpect(jsonPath("$.distanceKm").value(7.5));

        String updateBody = """
                {
                  "title": "Updated workout",
                  "category": "Strength",
                  "durationMinutes": 50,
                  "distanceKm": 0.0,
                  "notes": "updated via HTTP"
                }
                """;

        mockMvc.perform(put("/api/workouts/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated workout"))
                .andExpect(jsonPath("$.category").value("Strength"));

        mockMvc.perform(delete("/api/workouts/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/workouts/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchEndpointUsesFullTextSearch() throws Exception {
        workoutRepository.save(new Workout(null, "Morning Run", "Cardio", 35, 5.0, "steady"));
        workoutRepository.save(new Workout(null, "Morningstar", "Strength", 45, 0.0, "not token"));
        workoutRepository.save(new Workout(null, "Morning Warmup", "Mobility", 15, 0.0, "stretch"));

        mockMvc.perform(get("/api/workouts/search").param("q", "morning run"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Morning Run"));

        mockMvc.perform(get("/api/workouts/search").param("q", "morning"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void analyticsUsePostgresViewAndStoredFunction() throws Exception {
        createWorkout("Fast ride", "Cardio", 30.0);
        createWorkout("Short run", "Cardio", 5.0);
        createWorkout("Strength only", "Strength", 0.0);

        mockMvc.perform(get("/api/workouts/analytics/speed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Fast ride"))
                .andExpect(jsonPath("$[0].speedKmh").value(60.0));

        mockMvc.perform(get("/api/workouts/analytics/count")
                        .param("category", "Cardio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("Cardio"))
                .andExpect(jsonPath("$.count").value(2));
    }

    private void createWorkouts(int count) {
        for (int i = 1; i <= count; i++) {
            String category = switch (i % 3) {
                case 0 -> "Cardio";
                case 1 -> "Strength";
                default -> "Mobility";
            };
            createWorkout("Workout %02d".formatted(i), category, i * 0.5);
        }
    }

    private void createWorkout(String title, String category) {
        createWorkout(title, category, 1.0);
    }

    private void createWorkout(String title, String category, double distanceKm) {
        workoutRepository.save(new Workout(
                null, title, category, 30, distanceKm, "integration test"));
    }
}
