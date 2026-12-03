package com.example.games.repository;
import com.example.games.domain.Game;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JpaGameRepositoryAdapter implements GameRepository {
    private final GameJpaRepository jpa;
    public JpaGameRepositoryAdapter(GameJpaRepository jpa) { this.jpa = jpa; }
    @Override public List<Game> findAll() { return jpa.findAll(); }
    @Override public Optional<Game> findById(Long id) { return jpa.findById(id); }
    @Override public Game save(Game game) { return jpa.save(game); }
    @Override public void deleteById(Long id) { jpa.deleteById(id); }
    @Override public boolean existsById(Long id) { return jpa.existsById(id); }
    @Override public Page<Game> findAll(Pageable pageable) { return jpa.findAll(pageable); }
    @Override public Page<Game> findByGenreContainingIgnoreCase(String genre, Pageable pageable) { return jpa.findByGenreContainingIgnoreCase(genre, pageable); }
}
