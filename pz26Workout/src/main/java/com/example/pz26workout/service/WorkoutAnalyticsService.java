package com.example.pz26workout.service;

import com.example.pz26workout.repository.WorkoutAnalyticsRepository;
import com.example.pz26workout.web.dto.CategoryCountDto;
import com.example.pz26workout.web.dto.WorkoutSpeedDto;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@Profile("!inmemory")
public class WorkoutAnalyticsService {

    private final WorkoutAnalyticsRepository analyticsRepository;

    public WorkoutAnalyticsService(WorkoutAnalyticsRepository analyticsRepository) {
        this.analyticsRepository = analyticsRepository;
    }

    public List<WorkoutSpeedDto> getSpeedView() {
        return analyticsRepository.findSpeedRows().stream()
                .map(row -> new WorkoutSpeedDto(
                        ((Number) row[0]).longValue(),
                        (String) row[1],
                        (String) row[2],
                        (BigDecimal) row[3]
                ))
                .toList();
    }

    public CategoryCountDto countByCategory(String category) {
        Long count = analyticsRepository.countByCategory(category);
        return new CategoryCountDto(category, count == null ? 0 : count);
    }
}
