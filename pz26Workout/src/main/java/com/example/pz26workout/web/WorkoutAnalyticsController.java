package com.example.pz26workout.web;

import com.example.pz26workout.service.WorkoutAnalyticsService;
import com.example.pz26workout.web.dto.CategoryCountDto;
import com.example.pz26workout.web.dto.WorkoutSpeedDto;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/workouts/analytics")
@Profile("!inmemory")
public class WorkoutAnalyticsController {

    private final WorkoutAnalyticsService analyticsService;

    public WorkoutAnalyticsController(WorkoutAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/speed")
    public List<WorkoutSpeedDto> speed() {
        return analyticsService.getSpeedView();
    }

    @GetMapping("/count")
    public CategoryCountDto count(@RequestParam String category) {
        return analyticsService.countByCategory(category);
    }
}
