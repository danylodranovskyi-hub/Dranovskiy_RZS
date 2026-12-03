package com.example.games.service;
import com.example.games.dto.*;
import org.springframework.data.domain.Pageable;
import java.util.List;
public interface GameService {
    List<GameResponse> findAll();
    PageDto<GameResponse> page(Pageable pageable);
    PageDto<GameResponse> pageByGenre(String genre, Pageable pageable);
    GameResponse findById(Long id);
    GameResponse create(GameRequest request);
    GameResponse update(Long id, GameRequest request);
    void delete(Long id);
}
