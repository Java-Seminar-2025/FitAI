package com.fitai.fitai.dto;

import com.fitai.fitai.model.ActivityLevel;
import com.fitai.fitai.model.FitnessGoal;
import com.fitai.fitai.model.Gender;

public record ProfileResponse(
        Gender gender,
        Integer age,
        Double heightCm,
        Double weightKg,
        FitnessGoal fitnessGoal,
        ActivityLevel activityLevel,
        String experienceLevel,
        Integer trainingDays,
        Double bmi,
        String bmiCategory,
        Integer maintenanceCalories,
        Integer targetCalories,
        Integer weeklyDone,
        Integer weeklyPercent) {
}
