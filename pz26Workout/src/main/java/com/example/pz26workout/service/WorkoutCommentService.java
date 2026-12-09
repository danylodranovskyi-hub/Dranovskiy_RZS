package com.example.pz26workout.service;

import com.example.pz26workout.domain.WorkoutComment;
import com.example.pz26workout.exception.WorkoutCommentNotFoundException;
import com.example.pz26workout.exception.WorkoutNotFoundException;
import com.example.pz26workout.repository.WorkoutCommentRepository;
import com.example.pz26workout.repository.WorkoutRepository;
import com.example.pz26workout.web.dto.WorkoutCommentDto;
import com.example.pz26workout.web.dto.WorkoutCommentRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;

@Service
public class WorkoutCommentService {

    private final WorkoutRepository workoutRepository;
    private final WorkoutCommentRepository commentRepository;

    public WorkoutCommentService(WorkoutRepository workoutRepository,
                                 WorkoutCommentRepository commentRepository) {
        this.workoutRepository = workoutRepository;
        this.commentRepository = commentRepository;
    }

    public List<WorkoutCommentDto> findByWorkoutId(Long workoutId) {
        ensureWorkoutExists(workoutId);
        return commentRepository.findByWorkoutIdOrderByCreatedAtDesc(workoutId).stream()
                .map(WorkoutCommentService::toDto)
                .toList();
    }

    public WorkoutCommentDto findById(Long workoutId, String commentId) {
        ensureWorkoutExists(workoutId);
        WorkoutComment comment = findComment(commentId);
        ensureCommentBelongsToWorkout(comment, workoutId);
        return toDto(comment);
    }

    public WorkoutCommentDto create(Long workoutId, WorkoutCommentRequest request) {
        ensureWorkoutExists(workoutId);

        WorkoutComment comment = new WorkoutComment();
        comment.setWorkoutId(workoutId);
        comment.setAuthor(request.author().trim());
        comment.setText(request.text().trim());
        comment.setCreatedAt(Instant.now());

        WorkoutComment saved = commentRepository.save(comment);
        return toDto(saved);
    }

    public WorkoutCommentDto update(Long workoutId, String commentId, WorkoutCommentRequest request) {
        ensureWorkoutExists(workoutId);
        WorkoutComment comment = findComment(commentId);
        ensureCommentBelongsToWorkout(comment, workoutId);

        comment.setAuthor(request.author().trim());
        comment.setText(request.text().trim());
        WorkoutComment saved = commentRepository.save(comment);
        return toDto(saved);
    }

    public void delete(Long workoutId, String commentId) {
        ensureWorkoutExists(workoutId);
        WorkoutComment comment = findComment(commentId);
        ensureCommentBelongsToWorkout(comment, workoutId);
        commentRepository.delete(comment);
    }

    private void ensureWorkoutExists(Long workoutId) {
        if (workoutRepository.findById(workoutId).isEmpty()) {
            throw new WorkoutNotFoundException(workoutId);
        }
    }

    private WorkoutComment findComment(String commentId) {
        if (!StringUtils.hasText(commentId)) {
            throw new WorkoutCommentNotFoundException(commentId);
        }
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new WorkoutCommentNotFoundException(commentId));
    }

    private void ensureCommentBelongsToWorkout(WorkoutComment comment, Long workoutId) {
        if (comment.getWorkoutId() == null || !comment.getWorkoutId().equals(workoutId)) {
            throw new WorkoutCommentNotFoundException(comment.getId());
        }
    }

    private static WorkoutCommentDto toDto(WorkoutComment comment) {
        return new WorkoutCommentDto(
                comment.getId(),
                comment.getWorkoutId(),
                comment.getAuthor(),
                comment.getText(),
                comment.getCreatedAt()
        );
    }
}
