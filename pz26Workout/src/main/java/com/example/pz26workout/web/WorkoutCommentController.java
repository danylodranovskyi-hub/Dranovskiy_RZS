package com.example.pz26workout.web;

import com.example.pz26workout.service.WorkoutCommentService;
import com.example.pz26workout.web.dto.WorkoutCommentDto;
import com.example.pz26workout.web.dto.WorkoutCommentRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/workouts")
public class WorkoutCommentController {

    private final WorkoutCommentService commentService;

    public WorkoutCommentController(WorkoutCommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/{workoutId}/comments")
    public List<WorkoutCommentDto> findByWorkoutId(@PathVariable Long workoutId) {
        return commentService.findByWorkoutId(workoutId);
    }

    @GetMapping("/{workoutId}/comments/{commentId}")
    public WorkoutCommentDto findById(@PathVariable Long workoutId, @PathVariable String commentId) {
        return commentService.findById(workoutId, commentId);
    }

    @PostMapping("/{workoutId}/comments")
    public ResponseEntity<WorkoutCommentDto> create(
            @PathVariable Long workoutId,
            @Valid @RequestBody WorkoutCommentRequest request
    ) {
        WorkoutCommentDto created = commentService.create(workoutId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{workoutId}/comments/{commentId}")
    public WorkoutCommentDto update(
            @PathVariable Long workoutId,
            @PathVariable String commentId,
            @Valid @RequestBody WorkoutCommentRequest request
    ) {
        return commentService.update(workoutId, commentId, request);
    }

    @DeleteMapping("/{workoutId}/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long workoutId, @PathVariable String commentId) {
        commentService.delete(workoutId, commentId);
    }
}
