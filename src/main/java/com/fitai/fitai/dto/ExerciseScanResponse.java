package com.fitai.fitai.dto;

public record ExerciseScanResponse(
        boolean validImage,
        Long matchedExerciseId,
        String macthedExerciseName,
        String gifUrl,
        String detectedName,
        double confidence
) {
}
