package com.example.games.mongo;
import org.springframework.data.annotation.Id; import org.springframework.data.mongodb.core.mapping.Document; import java.time.Instant;
@Document("comments")
public class Comment {
  @Id private String id; private Long gameId; private String author; private String text; private Instant createdAt;
  public Comment(){} public Comment(String id, Long gameId, String author, String text, Instant createdAt){this.id=id;this.gameId=gameId;this.author=author;this.text=text;this.createdAt=createdAt;}
  public String getId(){return id;} public void setId(String id){this.id=id;} public Long getGameId(){return gameId;} public void setGameId(Long gameId){this.gameId=gameId;}
  public String getAuthor(){return author;} public void setAuthor(String author){this.author=author;} public String getText(){return text;} public void setText(String text){this.text=text;}
  public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant createdAt){this.createdAt=createdAt;}
}
