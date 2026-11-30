package com.fitai.fitai.dto;

import com.fitai.fitai.model.ActivityLevel;
import com.fitai.fitai.model.FitnessGoal;
import com.fitai.fitai.model.Gender;
import jakarta.validation.constraints.*;

public record OnboardingRequest(
        @NotNull Gender gender,
        @NotNull @Min(12) @Max(100) Integer age,
        @NotNull @Min(60) @Max(250) Double heightCm,
        @NotNull @DecimalMin("30.0") @DecimalMax("300.0") Double weightKg,
        @NotNull FitnessGoal fitnessGoal,
        @NotNull ActivityLevel activityLevel,
        @NotNull @Min(1) @Max(7) Integer trainingDays) {
}
