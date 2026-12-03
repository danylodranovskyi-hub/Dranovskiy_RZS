package com.example.games.mongo;
import java.time.Instant;
public record CommentResponse(String id, Long gameId, String author, String text, Instant createdAt) {
  static CommentResponse from(Comment c){ return new CommentResponse(c.getId(), c.getGameId(), c.getAuthor(), c.getText(), c.getCreatedAt()); }
}
