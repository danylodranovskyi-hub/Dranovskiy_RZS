package com.example.games.repository;
import com.example.games.domain.Game; import org.springframework.data.domain.*; import java.util.*;
public interface GameRepository {
    List<Game> findAll(); Optional<Game> findById(Long id); Game save(Game game); void deleteById(Long id); boolean existsById(Long id);
    Page<Game> findAll(Pageable pageable); Page<Game> findByGenreContainingIgnoreCase(String genre, Pageable pageable);
    List<Game> searchFullText(String q);
}
