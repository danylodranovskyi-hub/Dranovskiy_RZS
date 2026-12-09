package com.example.pz25workout.web;

import com.example.pz25workout.service.WorkoutService;
import com.example.pz25workout.web.dto.PageDto;
import com.example.pz25workout.web.dto.WorkoutCardDto;
import com.example.pz25workout.web.dto.WorkoutDetailDto;
import com.example.pz25workout.web.dto.WorkoutRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/workouts")
public class WorkoutController {

    private final WorkoutService workoutService;

    public WorkoutController(WorkoutService workoutService) {
        this.workoutService = workoutService;
    }

    @GetMapping
    public List<WorkoutCardDto> getAll() {
        return workoutService.getAll();
    }

    @GetMapping("/page")
    public PageDto<WorkoutCardDto> getPage(
            @PageableDefault(size = 10, sort = "title", direction = Sort.Direction.ASC) Pageable pageable,
            @RequestParam(required = false) String category
    ) {
        return workoutService.getPage(pageable, category);
    }

    @GetMapping("/search")
    public List<WorkoutCardDto> search(@RequestParam(name = "q", required = false, defaultValue = "") String q) {
        return workoutService.searchFullText(q);
    }

    @GetMapping("/{id}")
    public WorkoutDetailDto getById(@PathVariable Long id) {
        return workoutService.getById(id);
    }

    @PostMapping
    public ResponseEntity<WorkoutDetailDto> create(@Valid @RequestBody WorkoutRequest request) {
        WorkoutDetailDto created = workoutService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public WorkoutDetailDto update(@PathVariable Long id, @Valid @RequestBody WorkoutRequest request) {
        return workoutService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        workoutService.delete(id);
    }
}
