
package com.fitai.fitai.dto.ai;

import java.util.List;

public record GeneratedTrainingPlan(
        String name,
        List<GeneratedWorkout> workouts
) {
}
