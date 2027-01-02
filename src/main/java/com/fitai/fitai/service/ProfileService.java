package com.fitai.fitai.service;

import com.fitai.fitai.dto.OnboardingRequest;
import com.fitai.fitai.dto.ProfileResponse;
import com.fitai.fitai.exception.ResourceNotFoundException;
import com.fitai.fitai.model.ActivityLevel;
import com.fitai.fitai.model.FitnessGoal;
import com.fitai.fitai.model.FitnessProfile;
import com.fitai.fitai.model.Gender;
import com.fitai.fitai.repository.FitnessProfileRepository;
import com.fitai.fitai.repository.WorkoutHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;

@Service
@RequiredArgsConstructor
public class ProfileService {

   // ispod ovoga ne preporučujemo unos kalorija
   private static final int MIN_CALORIES = 1200;

   private final FitnessProfileRepository fitnessProfileRepository;
   private final WorkoutHistoryRepository workoutHistoryRepository;
   private final OnboardingService onboardingService;

   public ProfileResponse getProfile(String username) {
      FitnessProfile profile = fitnessProfileRepository.findByUserUsername(username)
              .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
      return toResponse(profile, username);
   }

   public ProfileResponse updateProfile(String username, OnboardingRequest request) {
      onboardingService.saveOnboarding(username, request);
      return getProfile(username);
   }

   private ProfileResponse toResponse(FitnessProfile p, String username) {
      Double bmi = calculateBmi(p.getHeightCm(), p.getWeightKg());

      Integer maintenance = null;
      Integer target = null;
      if (hasCalorieData(p)) {
         maintenance = maintenanceCalories(p);
         target = Math.max(MIN_CALORIES, maintenance + goalAdjustment(p.getFitnessGoal()));
      }

      int done = trainingDaysThisWeek(username);

      return new ProfileResponse(
              p.getGender(),
              p.getAge(),
              p.getHeightCm(),
              p.getWeightKg(),
              p.getFitnessGoal(),
              p.getActivityLevel(),
              p.getExperienceLevel(),
              p.getTrainingDays(),
              bmi,
              bmiCategory(bmi),
              maintenance,
              target,
              done,
              percent(done, p.getTrainingDays()));
   }

   // ---------- BMI ----------

   private Double calculateBmi(Double heightCm, Double weightKg) {
      if (heightCm == null || weightKg == null) {
         return null;
      }
      double meters = heightCm / 100.0;
      return Math.round(weightKg / (meters * meters) * 10.0) / 10.0;
   }

   // WHO kategorije
   private String bmiCategory(Double bmi) {
      if (bmi == null) {
         return null;
      }
      if (bmi < 18.5) {
         return "Underweight";
      }
      if (bmi < 25.0) {
         return "Normal weight";
      }
      if (bmi < 30.0) {
         return "Overweight";
      }
      return "Obesity";
   }

   // ---------- Kalorije (Mifflin-St Jeor) ----------

   private boolean hasCalorieData(FitnessProfile p) {
      return p.getGender() != null && p.getAge() != null && p.getHeightCm() != null
              && p.getWeightKg() != null && p.getActivityLevel() != null && p.getFitnessGoal() != null;
   }

   private int maintenanceCalories(FitnessProfile p) {
      double bmr = 10 * p.getWeightKg() + 6.25 * p.getHeightCm() - 5 * p.getAge()
              + genderOffset(p.getGender());
      return (int) Math.round(bmr * activityFactor(p.getActivityLevel()));
   }

   // muškarci +5, žene -161, ostali srednja vrijednost
   private int genderOffset(Gender gender) {
      return switch (gender) {
         case MAN -> 5;
         case WOMAN -> -161;
         case NON_BINARY, OTHER -> -78;
      };
   }

   private double activityFactor(ActivityLevel level) {
      return switch (level) {
         case LIGHT -> 1.375;
         case MODERATE -> 1.55;
         case ACTIVE -> 1.725;
         case VERY_ACTIVE -> 1.9;
      };
   }

   private int goalAdjustment(FitnessGoal goal) {
      return switch (goal) {
         case LOSE_WEIGHT -> -500;
         case BUILD_MUSCLE -> 300;
         case STRENGTH, MAINTAIN, ENDURANCE -> 0;
      };
   }

   // ---------- Tjedni cilj treninga ----------

   // broj različitih dana s barem jednim zabilježenim treningom, od ponedjeljka
   private int trainingDaysThisWeek(String username) {
      LocalDateTime weekStart = LocalDate.now()
              .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
              .atStartOfDay();
      return (int) workoutHistoryRepository
              .findByUserUsernameAndCompletedAtAfter(username, weekStart)
              .stream()
              .map(h -> h.getCompletedAt().toLocalDate())
              .distinct()
              .count();
   }

   private int percent(int done, Integer goal) {
      if (goal == null || goal == 0) {
         return 0;
      }
      return Math.min(100, done * 100 / goal);
   }
}