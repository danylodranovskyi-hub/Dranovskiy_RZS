package com.example.pz26workout.web;

import com.example.pz26workout.AbstractPostgresIntegrationTest;
import com.example.pz26workout.domain.Workout;
import com.example.pz26workout.domain.WorkoutComment;
import com.example.pz26workout.repository.WorkoutCommentRepository;
import com.example.pz26workout.repository.WorkoutRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class WorkoutCommentPolyglotIntegrationTest extends AbstractPostgresIntegrationTest {

    @Container
    @ServiceConnection
    static final MongoDBContainer MONGO = new MongoDBContainer("mongo:7");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WorkoutRepository workoutRepository;

    @Autowired
    private WorkoutCommentRepository commentRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanStores() {
        jdbcTemplate.execute("DELETE FROM workouts");
        commentRepository.deleteAll();
    }

    @Test
    void commentFullCrudUsesMongoOnlyWhenPostgresWorkoutExists() throws Exception {
        // Polyglot link is checked in code: Mongo has no foreign key.
        mockMvc.perform(post("/api/workouts/999/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(commentJson("Danila", "Cannot attach to missing workout")))
                .andExpect(status().isNotFound());
        assertThat(commentRepository.count()).isZero();

        Workout workout = workoutRepository.save(new Workout(
                null, "Morning Run", "Cardio", 35, 5.0, "Postgres record"));
        Long workoutId = workout.getId();

        mockMvc.perform(post("/api/workouts/{id}/comments", workoutId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(commentJson("Danila", "Flexible note in Mongo")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.workoutId").value(workoutId))
                .andExpect(jsonPath("$.author").value("Danila"));

        mockMvc.perform(get("/api/workouts/{id}/comments", workoutId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].text").value("Flexible note in Mongo"));

        String commentId = commentRepository.findByWorkoutIdOrderByCreatedAtDesc(workoutId)
                .getFirst()
                .getId();

        mockMvc.perform(put("/api/workouts/{workoutId}/comments/{commentId}", workoutId, commentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(commentJson("Reviewer", "Updated in Mongo")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("Reviewer"))
                .andExpect(jsonPath("$.text").value("Updated in Mongo"));

        mockMvc.perform(get("/api/workouts/{workoutId}/comments/{commentId}", workoutId, commentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Updated in Mongo"));

        mockMvc.perform(delete("/api/workouts/{workoutId}/comments/{commentId}", workoutId, commentId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/workouts/{id}/comments", workoutId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        assertThat(workoutRepository.findById(workoutId)).isPresent();
        assertThat(commentRepository.findByWorkoutIdOrderByCreatedAtDesc(workoutId)).isEmpty();
    }

    private String commentJson(String author, String text) {
        return """
                {"author":"%s","text":"%s"}
                """.formatted(author, text);
    }
}
