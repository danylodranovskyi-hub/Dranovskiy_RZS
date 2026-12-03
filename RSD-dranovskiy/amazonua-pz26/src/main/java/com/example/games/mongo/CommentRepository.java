package com.example.games.mongo;
import org.springframework.data.mongodb.repository.MongoRepository; import java.util.List;
public interface CommentRepository extends MongoRepository<Comment, String> {
  List<Comment> findByGameIdOrderByCreatedAtDesc(Long gameId);
}
