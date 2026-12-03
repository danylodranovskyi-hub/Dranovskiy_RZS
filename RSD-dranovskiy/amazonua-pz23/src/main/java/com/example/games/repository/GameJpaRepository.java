package com.example.games.repository;
import com.example.games.domain.Game;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameJpaRepository extends JpaRepository<Game, Long> {
    Page<Game> findByGenreContainingIgnoreCase(String genre, Pageable pageable);
}
