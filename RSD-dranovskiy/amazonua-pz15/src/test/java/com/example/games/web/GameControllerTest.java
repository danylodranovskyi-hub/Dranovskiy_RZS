package com.example.games.web;

import com.example.games.dto.GameRequest;
import com.example.games.dto.GameResponse;
import com.example.games.exception.GameNotFoundException;
import com.example.games.exception.GlobalExceptionHandler;
import com.example.games.service.GameService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GameController.class)
@Import(GlobalExceptionHandler.class)
class GameControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean GameService service;

    @Test
    void getAll_returns200() throws Exception {
        when(service.findAll()).thenReturn(List.of(
                new GameResponse(1L, "Hades", "Roguelike", new BigDecimal("24.99"), "desc")));
        mockMvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Hades"));
    }

    @Test
    void getById_returns200() throws Exception {
        when(service.findById(1L)).thenReturn(new GameResponse(1L, "Hades", "Roguelike", new BigDecimal("24.99"), "desc"));
        mockMvc.perform(get("/api/games/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.genre").value("Roguelike"));
    }

    @Test
    void getById_missing_returns404Body() throws Exception {
        when(service.findById(99L)).thenThrow(new GameNotFoundException(99L));
        mockMvc.perform(get("/api/games/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void post_valid_returns201() throws Exception {
        GameRequest req = new GameRequest("Hades", "Roguelike", new BigDecimal("24.99"), "desc");
        when(service.create(any())).thenReturn(new GameResponse(1L, "Hades", "Roguelike", new BigDecimal("24.99"), "desc"));
        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void post_invalid_returns400Body() throws Exception {
        String bad = "{\"title\":\"\",\"genre\":\"\",\"price\":-1}";
        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bad))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void put_returns200() throws Exception {
        GameRequest req = new GameRequest("Hades II", "Roguelike", new BigDecimal("29.99"), "d");
        when(service.update(eq(1L), any())).thenReturn(new GameResponse(1L, "Hades II", "Roguelike", new BigDecimal("29.99"), "d"));
        mockMvc.perform(put("/api/games/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Hades II"));
    }

    @Test
    void delete_existing_returns204() throws Exception {
        mockMvc.perform(delete("/api/games/1")).andExpect(status().isNoContent());
    }

    @Test
    void delete_missing_returns404() throws Exception {
        doThrow(new GameNotFoundException(5L)).when(service).delete(5L);
        mockMvc.perform(delete("/api/games/5"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
