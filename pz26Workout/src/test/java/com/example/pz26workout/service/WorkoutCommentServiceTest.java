package com.example.pz26workout.service;

import com.example.pz26workout.domain.Workout;
import com.example.pz26workout.domain.WorkoutComment;
import com.example.pz26workout.exception.WorkoutNotFoundException;
import com.example.pz26workout.repository.WorkoutCommentRepository;
import com.example.pz26workout.repository.WorkoutRepository;
import com.example.pz26workout.web.dto.WorkoutCommentRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkoutCommentServiceTest {

    @Mock
    private WorkoutRepository workoutRepository;

    @Mock
    private WorkoutCommentRepository commentRepository;

    @InjectMocks
    private WorkoutCommentService service;

    @Test
    void create_checksWorkoutExistsBeforeSavingDocument() {
        when(workoutRepository.findById(1L)).thenReturn(Optional.of(workout(1L)));
        when(commentRepository.save(any(WorkoutComment.class))).thenAnswer(invocation -> {
            WorkoutComment comment = invocation.getArgument(0);
            comment.setId("comment-1");
            return comment;
        });

        var result = service.create(1L, new WorkoutCommentRequest(" Danila ", " Great workout "));

        assertThat(result.id()).isEqualTo("comment-1");
        assertThat(result.workoutId()).isEqualTo(1L);
        assertThat(result.author()).isEqualTo("Danila");
        assertThat(result.text()).isEqualTo("Great workout");
        assertThat(result.createdAt()).isNotNull();
    }

    @Test
    void create_whenWorkoutDoesNotExist_throws404ConditionAndDoesNotSaveToMongo() {
        when(workoutRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(999L, new WorkoutCommentRequest("A", "B")))
                .isInstanceOf(WorkoutNotFoundException.class);
        verify(commentRepository, never()).save(any(WorkoutComment.class));
    }

    @Test
    void findByWorkoutId_checksWorkoutAndUsesDerivedMongoQuery() {
        Instant createdAt = Instant.now();
        WorkoutComment comment = new WorkoutComment("c1", 1L, "A", "text", createdAt);
        when(workoutRepository.findById(1L)).thenReturn(Optional.of(workout(1L)));
        when(commentRepository.findByWorkoutIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(comment));

        var result = service.findByWorkoutId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().id()).isEqualTo("c1");
        verify(commentRepository).findByWorkoutIdOrderByCreatedAtDesc(1L);
    }

    private Workout workout(Long id) {
        return new Workout(id, "Morning Run", "Cardio", 30, 5.0, null);
    }
}
