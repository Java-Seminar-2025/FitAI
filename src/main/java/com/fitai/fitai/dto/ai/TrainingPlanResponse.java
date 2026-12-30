package com.fitai.fitai.dto.ai;

import java.time.LocalDateTime;
import java.util.List;

public record TrainingPlanResponse(
        Integer id,
        String name,
        LocalDateTime createdAt,
        List<WorkoutResponse> workouts
) {
}
