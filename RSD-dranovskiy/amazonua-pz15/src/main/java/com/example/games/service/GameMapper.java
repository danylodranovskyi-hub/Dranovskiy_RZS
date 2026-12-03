package com.example.games.service;

import com.example.games.domain.Game;
import com.example.games.dto.GameRequest;
import com.example.games.dto.GameResponse;
import org.springframework.stereotype.Component;

@Component
public class GameMapper {
    public Game toEntity(GameRequest request) {
        return new Game(null, request.title(), request.genre(), request.price(), request.description());
    }

    public void update(Game game, GameRequest request) {
        game.setTitle(request.title());
        game.setGenre(request.genre());
        game.setPrice(request.price());
        game.setDescription(request.description());
    }

    public GameResponse toResponse(Game game) {
        return new GameResponse(game.getId(), game.getTitle(), game.getGenre(), game.getPrice(), game.getDescription());
    }
}
