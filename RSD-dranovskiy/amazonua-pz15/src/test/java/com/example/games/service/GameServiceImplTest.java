package com.example.games.service;

import com.example.games.domain.Game;
import com.example.games.dto.GameRequest;
import com.example.games.dto.GameResponse;
import com.example.games.exception.GameNotFoundException;
import com.example.games.repository.GameRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GameServiceImplTest {
    private GameRepository repository;
    private GameMapper mapper;
    private GameServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(GameRepository.class);
        mapper = new GameMapper();
        service = new GameServiceImpl(repository, mapper);
    }

    @Test
    void findById_existing_returnsDto() {
        Game game = new Game(1L, "Hades", "Roguelike", new BigDecimal("24.99"), "Action roguelike");
        when(repository.findById(1L)).thenReturn(Optional.of(game));

        GameResponse result = service.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("Hades");
        verify(repository).findById(1L);
    }

    @Test
    void findById_missing_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(GameNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void create_savesAndReturnsWithId() {
        when(repository.save(any(Game.class))).thenAnswer(inv -> {
            Game g = inv.getArgument(0);
            g.setId(10L);
            return g;
        });
        GameRequest request = new GameRequest("Hades", "Roguelike", new BigDecimal("24.99"), "desc");

        GameResponse result = service.create(request);

        assertThat(result.id()).isEqualTo(10L);
        assertThat(result.title()).isEqualTo("Hades");
        verify(repository).save(any(Game.class));
    }
}
