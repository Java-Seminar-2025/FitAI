
package com.fitai.fitai.dto.ai;

import java.util.List;

public record GeneratedWorkout(
        String name,
        String day,
        List<GeneratedExercise> exercises
) {
}
