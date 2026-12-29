
package com.fitai.fitai.dto.ai;

import java.util.List;

public record WorkoutResponse(
        Integer id,
        String name,
        String day,
        List<WorkoutExerciseResponse> exercises
) {
}
