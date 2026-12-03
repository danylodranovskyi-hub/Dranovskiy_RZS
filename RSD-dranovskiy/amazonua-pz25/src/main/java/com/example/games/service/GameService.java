package com.example.games.service;
import com.example.games.dto.*; import org.springframework.data.domain.Pageable; import java.util.List;
public interface GameService {
  PageDto<GameResponse> page(Pageable pageable); PageDto<GameResponse> pageByGenre(String genre, Pageable pageable);
  List<GameResponse> search(String q);
  GameResponse findById(Long id); GameResponse create(GameRequest r); GameResponse update(Long id, GameRequest r); void delete(Long id);
}
