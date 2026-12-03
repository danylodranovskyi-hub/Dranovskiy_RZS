package com.example.games.service;
import com.example.games.domain.Game;
import com.example.games.dto.GameRequest;
import com.example.games.dto.GameResponse;
import org.springframework.stereotype.Component;
@Component
public class GameMapper {
    public Game toEntity(GameRequest r){ return new Game(null,r.title(),r.genre(),r.price(),r.description()); }
    public void update(Game g, GameRequest r){ g.setTitle(r.title()); g.setGenre(r.genre()); g.setPrice(r.price()); g.setDescription(r.description()); }
    public GameResponse toResponse(Game g){ return new GameResponse(g.getId(),g.getTitle(),g.getGenre(),g.getPrice(),g.getDescription()); }
}
