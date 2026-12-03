package com.example.games.mongo;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CommentController {
    private final CommentService service;
    public CommentController(CommentService service) { this.service = service; }

    @GetMapping("/api/games/{gameId}/comments")
    public List<CommentResponse> list(@PathVariable Long gameId) { return service.list(gameId); }

    @PostMapping("/api/games/{gameId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse add(@PathVariable Long gameId, @Valid @RequestBody CommentRequest request) { return service.add(gameId, request); }

    @DeleteMapping("/api/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String commentId) { service.delete(commentId); }
}
