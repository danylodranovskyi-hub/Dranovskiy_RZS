package com.example.games.service;

import com.example.games.dto.GameRequest;
import com.example.games.dto.GameResponse;
import java.util.List;

public interface GameService {
    List<GameResponse> findAll();
    GameResponse findById(Long id);
    GameResponse create(GameRequest request);
    GameResponse update(Long id, GameRequest request);
    void delete(Long id);
}
