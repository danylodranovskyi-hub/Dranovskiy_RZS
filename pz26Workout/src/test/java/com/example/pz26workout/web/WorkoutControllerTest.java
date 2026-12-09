package com.example.pz26workout.web;

import com.example.pz26workout.exception.WorkoutNotFoundException;
import com.example.pz26workout.service.WorkoutService;
import com.example.pz26workout.web.dto.WorkoutCardDto;
import com.example.pz26workout.web.dto.WorkoutDetailDto;
import com.example.pz26workout.web.dto.WorkoutRequest;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WorkoutController.class)
@TestPropertySource(properties = "logging.level.com.example.pz26workout.web.GlobalExceptionHandler=OFF")
class WorkoutControllerTest {

    private static final String BASE_URL = "/api/workouts";

    private static final String VALID_REQUEST = """
            {
              "title": "Morning Run",
              "category": "Cardio",
              "durationMinutes": 30,
              "distanceKm": 5.0,
              "notes": "Easy pace"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WorkoutService workoutService;

    @Test
    void getAll_returnsListOfCards() throws Exception {
        when(workoutService.getAll()).thenReturn(List.of(
                new WorkoutCardDto(1L, "Morning Run", "Cardio", 30),
                new WorkoutCardDto(2L, "Full Body Strength", "Strength", 45)
        ));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Morning Run"))
                .andExpect(jsonPath("$[0].category").value("Cardio"))
                .andExpect(jsonPath("$[0].durationMinutes").value(30))
                .andExpect(jsonPath("$[1].title").value("Full Body Strength"));

        verify(workoutService).getAll();
    }

    @Test
    void getById_whenFound_returnsDetails() throws Exception {
        when(workoutService.getById(7L))
                .thenReturn(new WorkoutDetailDto(7L, "Morning Run", "Cardio", 30, 5.0, "Easy pace"));

        mockMvc.perform(get(BASE_URL + "/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.title").value("Morning Run"))
                .andExpect(jsonPath("$.category").value("Cardio"))
                .andExpect(jsonPath("$.durationMinutes").value(30))
                .andExpect(jsonPath("$.distanceKm").value(5.0))
                .andExpect(jsonPath("$.notes").value("Easy pace"));

        verify(workoutService).getById(7L);
    }

    @Test
    void getById_whenMissing_returns404WithStructuredBody() throws Exception {
        when(workoutService.getById(999L)).thenThrow(new WorkoutNotFoundException(999L));

        mockMvc.perform(get(BASE_URL + "/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Workout not found with id: 999"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    void create_withValidBody_returns201AndCreatedResource() throws Exception {
        when(workoutService.create(any(WorkoutRequest.class)))
                .thenReturn(new WorkoutDetailDto(10L, "Morning Run", "Cardio", 30, 5.0, "Easy pace"));

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("Morning Run"))
                .andExpect(jsonPath("$.category").value("Cardio"))
                .andExpect(jsonPath("$.distanceKm").value(5.0));

        ArgumentCaptor<WorkoutRequest> captor = ArgumentCaptor.forClass(WorkoutRequest.class);
        verify(workoutService).create(captor.capture());
        assertThat(captor.getValue())
                .isEqualTo(new WorkoutRequest("Morning Run", "Cardio", 30, 5.0, "Easy pace"));
    }

    @Test
    void create_withInvalidBody_returns400WithDetails() throws Exception {
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": " ",
                                  "category": "",
                                  "durationMinutes": 0,
                                  "distanceKm": -1.0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details").isNotEmpty())
                .andExpect(jsonPath("$.details").value(hasItem(containsString("title"))))
                .andExpect(jsonPath("$.details").value(hasItem(containsString("category"))))
                .andExpect(jsonPath("$.details").value(hasItem(containsString("durationMinutes"))))
                .andExpect(jsonPath("$.details").value(hasItem(containsString("distanceKm"))));

        verifyNoInteractions(workoutService);
    }

    @Test
    void create_withMalformedJson_returns400WithStructuredBody() throws Exception {
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Malformed or missing JSON request body"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details").isEmpty());

        verifyNoInteractions(workoutService);
    }

    @Test
    void update_withValidBody_returns200() throws Exception {
        when(workoutService.update(eq(7L), any(WorkoutRequest.class)))
                .thenReturn(new WorkoutDetailDto(7L, "Evening Ride", "Cardio", 60, 20.0, "Updated"));

        mockMvc.perform(put(BASE_URL + "/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Evening Ride",
                                  "category": "Cardio",
                                  "durationMinutes": 60,
                                  "distanceKm": 20.0,
                                  "notes": "Updated"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.title").value("Evening Ride"))
                .andExpect(jsonPath("$.durationMinutes").value(60))
                .andExpect(jsonPath("$.distanceKm").value(20.0));

        verify(workoutService).update(eq(7L), any(WorkoutRequest.class));
    }

    @Test
    void update_whenMissing_returns404WithStructuredBody() throws Exception {
        when(workoutService.update(eq(999L), any(WorkoutRequest.class)))
                .thenThrow(new WorkoutNotFoundException(999L));

        mockMvc.perform(put(BASE_URL + "/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Workout not found with id: 999"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    void update_withMissingFields_returns400WithDetails() throws Exception {
        mockMvc.perform(put(BASE_URL + "/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details").value(hasItem(containsString("title"))))
                .andExpect(jsonPath("$.details").value(hasItem(containsString("category"))))
                .andExpect(jsonPath("$.details").value(hasItem(containsString("durationMinutes"))))
                .andExpect(jsonPath("$.details").value(hasItem(containsString("distanceKm"))));

        verifyNoInteractions(workoutService);
    }

    @Test
    void delete_whenFound_returns204() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/7"))
                .andExpect(status().isNoContent());

        verify(workoutService).delete(7L);
    }

    @Test
    void delete_whenMissing_returns404WithStructuredBody() throws Exception {
        doThrow(new WorkoutNotFoundException(7L)).when(workoutService).delete(7L);

        mockMvc.perform(delete(BASE_URL + "/7"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Workout not found with id: 7"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    void getById_withNonNumericId_returns400WithStructuredBody() throws Exception {
        mockMvc.perform(get(BASE_URL + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(containsString("id")))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    void unsupportedMethod_returns405WithStructuredBody() throws Exception {
        mockMvc.perform(patch(BASE_URL))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.error").value("Method Not Allowed"))
                .andExpect(jsonPath("$.message").value(containsString("PATCH")))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details").isEmpty());

        verifyNoInteractions(workoutService);
    }

    @Test
    void unsupportedMediaType_returns415WithStructuredBody() throws Exception {
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("plain text"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(jsonPath("$.error").value("Unsupported Media Type"))
                .andExpect(jsonPath("$.message").value(containsString("text/plain")))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details").isEmpty());

        verifyNoInteractions(workoutService);
    }

    @Test
    void unknownEndpoint_returns404WithStructuredBody() throws Exception {
        mockMvc.perform(get("/api/unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details").isEmpty());
    }

    @Test
    void unexpectedError_returns500WithStructuredBody() throws Exception {
        when(workoutService.getAll()).thenThrow(new IllegalStateException("boom"));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("Unexpected server error"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details").isEmpty());
    }
}
