package com.fitai.fitai.dto;

public record ExerciseScanResponse(
        boolean validFitnessImage,
        Integer matchedExerciseId,
        String macthedExerciseName,
        String gifUrl,
        String detectedName,
        double confidence
) {
}
