
package com.fitai.fitai.dto.ai;

import java.util.List;

public record TrainingPlanResponse(
        Integer id,
        String name,
        List<WorkoutResponse> workouts
) {
}
