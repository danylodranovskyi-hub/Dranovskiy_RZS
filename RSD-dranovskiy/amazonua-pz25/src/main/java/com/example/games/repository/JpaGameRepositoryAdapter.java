package com.example.games.repository;
import com.example.games.domain.Game; import org.springframework.context.annotation.Primary; import org.springframework.data.domain.*; import org.springframework.stereotype.Repository;
import java.util.*;
@Repository @Primary
public class JpaGameRepositoryAdapter implements GameRepository {
    private final GameJpaRepository jpa; public JpaGameRepositoryAdapter(GameJpaRepository jpa){this.jpa=jpa;}
    public List<Game> findAll(){return jpa.findAll();} public Optional<Game> findById(Long id){return jpa.findById(id);}
    public Game save(Game g){return jpa.save(g);} public void deleteById(Long id){jpa.deleteById(id);} public boolean existsById(Long id){return jpa.existsById(id);}
    public Page<Game> findAll(Pageable p){return jpa.findAll(p);} public Page<Game> findByGenreContainingIgnoreCase(String g, Pageable p){return jpa.findByGenreContainingIgnoreCase(g,p);} 
    public List<Game> searchFullText(String q){return jpa.searchFullText(q);} 
}
