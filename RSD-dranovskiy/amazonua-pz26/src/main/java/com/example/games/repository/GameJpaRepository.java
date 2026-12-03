package com.example.games.repository;
import com.example.games.domain.Game; import org.springframework.data.jpa.repository.JpaRepository;
public interface GameJpaRepository extends JpaRepository<Game, Long> {}
