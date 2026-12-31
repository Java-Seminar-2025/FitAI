
package com.fitai.fitai.dto.ai;

public record WorkoutExerciseResponse(
        Integer id,
        Integer exerciseId,
        String exerciseName,
        String muscleGroup,
        String equipment,
        String gifUrl,
        Integer sets,
        Integer reps
) {
}
