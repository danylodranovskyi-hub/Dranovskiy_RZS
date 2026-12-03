package com.example.games.repository;
import com.example.games.domain.Game;
import org.springframework.data.domain.*; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param;
import java.util.List;
public interface GameJpaRepository extends JpaRepository<Game, Long> {
    Page<Game> findByGenreContainingIgnoreCase(String genre, Pageable pageable);

    @Query(value = """
        SELECT * FROM games
        WHERE search_vector @@ plainto_tsquery('simple', :q)
        ORDER BY ts_rank(search_vector, plainto_tsquery('simple', :q)) DESC, id
        """, nativeQuery = true)
    List<Game> searchFullText(@Param("q") String q);
}
