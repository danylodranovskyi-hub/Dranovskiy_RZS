package com.example.pz23workout.service;

import com.example.pz23workout.domain.Workout;
import com.example.pz23workout.exception.WorkoutNotFoundException;
import com.example.pz23workout.mapper.WorkoutMapper;
import com.example.pz23workout.repository.WorkoutRepository;
import com.example.pz23workout.web.dto.WorkoutCardDto;
import com.example.pz23workout.web.dto.WorkoutDetailDto;
import com.example.pz23workout.web.dto.WorkoutRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkoutServiceTest {

    @Mock
    private WorkoutRepository workoutRepository;

    @Mock
    private WorkoutMapper workoutMapper;

    @InjectMocks
    private WorkoutService workoutService;

    @Test
    void getAll_mapsEveryEntityToCardDto() {
        Workout first = new Workout(1L, "Morning Run", "Cardio", 30, 5.0, "Easy");
        Workout second = new Workout(2L, "Full Body Strength", "Strength", 45, 0.0, "Gym");
        WorkoutCardDto firstDto = new WorkoutCardDto(1L, "Morning Run", "Cardio", 30);
        WorkoutCardDto secondDto = new WorkoutCardDto(2L, "Full Body Strength", "Strength", 45);

        when(workoutRepository.findAll()).thenReturn(List.of(first, second));
        when(workoutMapper.toCardDto(first)).thenReturn(firstDto);
        when(workoutMapper.toCardDto(second)).thenReturn(secondDto);

        List<WorkoutCardDto> result = workoutService.getAll();

        assertThat(result).containsExactly(firstDto, secondDto);
        verify(workoutRepository).findAll();
        verify(workoutMapper).toCardDto(first);
        verify(workoutMapper).toCardDto(second);
    }

    @Test
    void getById_whenFound_returnsDetailDto() {
        Long id = 7L;
        Workout workout = new Workout(id, "Morning Run", "Cardio", 30, 5.0, "Easy");
        WorkoutDetailDto detail = new WorkoutDetailDto(id, "Morning Run", "Cardio", 30, 5.0, "Easy");

        when(workoutRepository.findById(id)).thenReturn(Optional.of(workout));
        when(workoutMapper.toDetailDto(workout)).thenReturn(detail);

        WorkoutDetailDto result = workoutService.getById(id);

        assertThat(result).isSameAs(detail);
        verify(workoutRepository).findById(id);
        verify(workoutMapper).toDetailDto(workout);
    }

    @Test
    void getById_whenMissing_throwsNotFoundException() {
        Long id = 99L;
        when(workoutRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workoutService.getById(id))
                .isInstanceOf(WorkoutNotFoundException.class)
                .hasMessage("Workout not found with id: 99");

        verify(workoutRepository).findById(id);
        verify(workoutMapper, never()).toDetailDto(any(Workout.class));
    }

    @Test
    void create_resetsId_savesAndReturnsDetailDto() {
        WorkoutRequest request = new WorkoutRequest("Swimming", "Cardio", 40, 1.5, "Pool");
        Workout entity = new Workout(42L, "Old title", "Old category", 1, 0.0, "Old notes");
        WorkoutDetailDto detail = new WorkoutDetailDto(10L, "Swimming", "Cardio", 40, 1.5, "Pool");
        AtomicReference<Long> idAtSave = new AtomicReference<>();

        when(workoutMapper.toEntity(request)).thenReturn(entity);
        when(workoutRepository.save(entity)).thenAnswer(invocation -> {
            Workout toSave = invocation.getArgument(0);
            idAtSave.set(toSave.getId());
            toSave.setId(10L);
            return toSave;
        });
        when(workoutMapper.toDetailDto(entity)).thenReturn(detail);

        WorkoutDetailDto result = workoutService.create(request);

        assertThat(idAtSave.get()).isNull();
        assertThat(entity.getId()).isEqualTo(10L);
        assertThat(result).isSameAs(detail);
        verify(workoutMapper).toEntity(request);
        verify(workoutRepository).save(entity);
        verify(workoutMapper).toDetailDto(entity);
    }

    @Test
    void update_whenFound_appliesChanges_savesAndReturnsDetailDto() {
        Long id = 5L;
        WorkoutRequest request = new WorkoutRequest("Evening Ride", "Cardio", 60, 20.0, "Updated");
        Workout existing = new Workout(id, "Morning Run", "Cardio", 30, 5.0, "Easy");
        WorkoutDetailDto detail = new WorkoutDetailDto(id, "Evening Ride", "Cardio", 60, 20.0, "Updated");

        when(workoutRepository.findById(id)).thenReturn(Optional.of(existing));
        when(workoutRepository.save(existing)).thenReturn(existing);
        when(workoutMapper.toDetailDto(existing)).thenReturn(detail);

        WorkoutDetailDto result = workoutService.update(id, request);

        assertThat(result).isSameAs(detail);
        verify(workoutRepository).findById(id);
        verify(workoutMapper).applyRequest(existing, request);
        verify(workoutRepository).save(existing);
        verify(workoutMapper).toDetailDto(existing);
    }

    @Test
    void update_whenMissing_throwsNotFoundExceptionAndDoesNotSave() {
        Long id = 55L;
        WorkoutRequest request = new WorkoutRequest("Evening Ride", "Cardio", 60, 20.0, "Updated");
        when(workoutRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workoutService.update(id, request))
                .isInstanceOf(WorkoutNotFoundException.class)
                .hasMessage("Workout not found with id: 55");

        verify(workoutMapper, never()).applyRequest(any(Workout.class), any(WorkoutRequest.class));
        verify(workoutRepository, never()).save(any(Workout.class));
    }

    @Test
    void delete_whenRepositoryDeletes_finishesWithoutException() {
        Long id = 3L;
        when(workoutRepository.deleteById(id)).thenReturn(true);

        workoutService.delete(id);

        verify(workoutRepository).deleteById(id);
    }

    @Test
    void delete_whenRepositoryDoesNotDelete_throwsNotFoundException() {
        Long id = 3L;
        when(workoutRepository.deleteById(id)).thenReturn(false);

        assertThatThrownBy(() -> workoutService.delete(id))
                .isInstanceOf(WorkoutNotFoundException.class)
                .hasMessage("Workout not found with id: 3");

        verify(workoutRepository).deleteById(id);
    }
}
