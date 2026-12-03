package com.example.games.repository;
import com.example.games.domain.Game;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GameRepository {
    List<Game> findAll();
    Optional<Game> findById(Long id);
    Game save(Game game);
    void deleteById(Long id);
    boolean existsById(Long id);
    Page<Game> findAll(Pageable pageable);
    Page<Game> findByGenreContainingIgnoreCase(String genre, Pageable pageable);
}
