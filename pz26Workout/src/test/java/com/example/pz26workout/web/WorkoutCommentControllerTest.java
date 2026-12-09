package com.example.pz26workout.web;

import com.example.pz26workout.exception.WorkoutNotFoundException;
import com.example.pz26workout.service.WorkoutCommentService;
import com.example.pz26workout.web.dto.WorkoutCommentDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WorkoutCommentController.class)
class WorkoutCommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WorkoutCommentService commentService;

    @Test
    void listReturnsDtoArray() throws Exception {
        when(commentService.findByWorkoutId(1L)).thenReturn(List.of(
                new WorkoutCommentDto("c1", 1L, "Danila", "Great", Instant.parse("2026-12-01T10:00:00Z"))
        ));

        mockMvc.perform(get("/api/workouts/1/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].workoutId").value(1))
                .andExpect(jsonPath("$[0].text").value("Great"));
    }

    @Test
    void create_returns201ForValidDocument() throws Exception {
        when(commentService.create(eq(1L), any())).thenReturn(
                new WorkoutCommentDto("c1", 1L, "Danila", "Great", Instant.now()));

        mockMvc.perform(post("/api/workouts/1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"author":"Danila","text":"Great workout"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("c1"))
                .andExpect(jsonPath("$.workoutId").value(1));
    }

    @Test
    void create_returns400ForBlankText() throws Exception {
        mockMvc.perform(post("/api/workouts/1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"author":"Danila","text":"   "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void create_returns404WhenWorkoutDoesNotExist() throws Exception {
        doThrow(new WorkoutNotFoundException(999L)).when(commentService)
                .create(eq(999L), any());

        mockMvc.perform(post("/api/workouts/999/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"author":"Danila","text":"Great workout"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateAndDeleteWork() throws Exception {
        when(commentService.update(eq(1L), eq("c1"), any())).thenReturn(
                new WorkoutCommentDto("c1", 1L, "Danila", "Updated", Instant.now()));

        mockMvc.perform(put("/api/workouts/1/comments/c1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"author":"Danila","text":"Updated"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Updated"));

        mockMvc.perform(delete("/api/workouts/1/comments/c1"))
                .andExpect(status().isNoContent());
    }
}
