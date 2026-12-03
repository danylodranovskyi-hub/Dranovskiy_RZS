package com.example.games.mongo;

import com.example.games.exception.GameNotFoundException;
import com.example.games.repository.GameJpaRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class CommentService {
    private final CommentRepository commentRepository;
    private final GameJpaRepository gameRepository;

    public CommentService(CommentRepository commentRepository, GameJpaRepository gameRepository) {
        this.commentRepository = commentRepository;
        this.gameRepository = gameRepository;
    }

    public List<CommentResponse> list(Long gameId) {
        if (!gameRepository.existsById(gameId)) throw new GameNotFoundException(gameId);
        return commentRepository.findByGameIdOrderByCreatedAtDesc(gameId).stream().map(CommentResponse::from).toList();
    }

    public CommentResponse add(Long gameId, CommentRequest request) {
        if (!gameRepository.existsById(gameId)) throw new GameNotFoundException(gameId);
        Comment c = new Comment(null, gameId, request.author(), request.text(), Instant.now());
        return CommentResponse.from(commentRepository.save(c));
    }

    public void delete(String commentId) {
        commentRepository.deleteById(commentId);
    }
}
