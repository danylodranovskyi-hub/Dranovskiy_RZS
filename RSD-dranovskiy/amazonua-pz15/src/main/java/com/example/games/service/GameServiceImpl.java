package com.example.games.service;

import com.example.games.domain.Game;
import com.example.games.dto.GameRequest;
import com.example.games.dto.GameResponse;
import com.example.games.exception.GameNotFoundException;
import com.example.games.repository.GameRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GameServiceImpl implements GameService {
    private final GameRepository repository;
    private final GameMapper mapper;

    public GameServiceImpl(GameRepository repository, GameMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<GameResponse> findAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    public GameResponse findById(Long id) {
        Game game = repository.findById(id).orElseThrow(() -> new GameNotFoundException(id));
        return mapper.toResponse(game);
    }

    @Override
    public GameResponse create(GameRequest request) {
        Game saved = repository.save(mapper.toEntity(request));
        return mapper.toResponse(saved);
    }

    @Override
    public GameResponse update(Long id, GameRequest request) {
        Game existing = repository.findById(id).orElseThrow(() -> new GameNotFoundException(id));
        mapper.update(existing, request);
        return mapper.toResponse(repository.save(existing));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new GameNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
