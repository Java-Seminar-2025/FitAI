
package com.fitai.fitai.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitai.fitai.dto.ai.GeneratedExercise;
import com.fitai.fitai.dto.ai.GeneratedTrainingPlan;
import com.fitai.fitai.dto.ai.GeneratedWorkout;
import com.fitai.fitai.dto.ai.TrainingPlanResponse;
import com.fitai.fitai.dto.ai.WorkoutExerciseResponse;
import com.fitai.fitai.dto.ai.WorkoutResponse;
import com.fitai.fitai.exception.ResourceNotFoundException;
import com.fitai.fitai.model.Exercise;
import com.fitai.fitai.model.FitnessProfile;
import com.fitai.fitai.model.User;
import com.fitai.fitai.model.Workout;
import com.fitai.fitai.model.WorkoutExercise;
import com.fitai.fitai.model.WorkoutPlan;
import com.fitai.fitai.repository.ExerciseRepository;
import com.fitai.fitai.repository.FitnessProfileRepository;
import com.fitai.fitai.repository.UserRepository;
import com.fitai.fitai.repository.WorkoutExerciseRepository;
import com.fitai.fitai.repository.WorkoutPlanRepository;
import com.fitai.fitai.repository.WorkoutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AITrainingService {

   private final GeminiService geminiService;
   private final ObjectMapper objectMapper;

   private final FitnessProfileRepository fitnessProfileRepository;
   private final ExerciseRepository exerciseRepository;
   private final UserRepository userRepository;

   private final WorkoutPlanRepository workoutPlanRepository;
   private final WorkoutRepository workoutRepository;
   private final WorkoutExerciseRepository workoutExerciseRepository;

   /**
    * Generates and validates a plan for preview only.
    * Nothing is written to the database until the user confirms it.
    */
   @Transactional(readOnly = true)
   public TrainingPlanResponse generateTrainingPlan(
           String username,
           String additionalInstructions
   ) {

      FitnessProfile profile =
              fitnessProfileRepository.findByUserUsername(username)
                      .orElseThrow(() ->
                              new ResourceNotFoundException(
                                      "Fitness profile not found."
                              ));

      // 3. Get all exercises that actually exist in the database.
      List<Exercise> availableExercises = exerciseRepository.findAll()
              .stream()
              .filter(exercise -> exercise.getGifUrl() != null)
              .filter(exercise -> !exercise.getGifUrl().isBlank())
              .toList();

      if (availableExercises.isEmpty()) {
         throw new IllegalStateException(
                 "There are no exercises available in the database."
         );
      }

      // 4. Validate the profile before asking AI to generate a plan.
      validateProfile(profile);

      // 5. Build the prompt using real profile and exercise data.
      String prompt = buildPrompt(
              profile,
              availableExercises,
              additionalInstructions
      );

      // 6. Ask Gemini to generate the plan.
      String aiResponse = geminiService.generateContent(prompt);

      // 7. Convert Gemini's JSON response into our DTO.
      GeneratedTrainingPlan generatedPlan =
              parseGeneratedPlan(aiResponse);

      // 8. Validate all data returned by Gemini.
      validateGeneratedPlan(
              generatedPlan,
              profile.getTrainingDays(),
              availableExercises
      );

      // 9. Return an unsaved preview. The browser may discard it or confirm it.
      return getGeneratedPlanResponse(generatedPlan, availableExercises);
   }

   /**
    * Saves a previously generated plan after the user confirms it.
    * The plan is validated again because request data can be modified client-side.
    */
   @Transactional
   public TrainingPlanResponse saveGeneratedPlan(
           String username,
           GeneratedTrainingPlan generatedPlan
   ) {
      User user = userRepository.findByUsername(username)
              .orElseThrow(() ->
                      new ResourceNotFoundException("User not found."));

      FitnessProfile profile =
              fitnessProfileRepository.findByUserUsername(username)
                      .orElseThrow(() ->
                              new ResourceNotFoundException("Fitness profile not found."));

      List<Exercise> availableExercises = exerciseRepository.findAll();
      validateProfile(profile);
      validateGeneratedPlan(generatedPlan, profile.getTrainingDays(), availableExercises);

      WorkoutPlan savedPlan = savePlan(user, generatedPlan);
      return getPlanResponse(savedPlan.getId(), username);
   }

   /**
    * Returns all plans belonging to the specified user.
    */
   @Transactional(readOnly = true)
   public List<TrainingPlanResponse> getTrainingPlans(String username) {

      return workoutPlanRepository.findByUserUsername(username)
              .stream()
              .map(plan -> getPlanResponse(plan.getId(), username))
              .toList();
   }

   /**
    * Returns one plan only if it belongs to the specified user.
    */
   @Transactional(readOnly = true)
   public TrainingPlanResponse getTrainingPlan(
           Integer planId,
           String username
   ) {
      WorkoutPlan plan = findOwnedPlan(planId, username);
      return getPlanResponse(plan.getId(), username);
   }

   /**
    * Deletes a plan only if it belongs to the specified user.
    */
   @Transactional
   public void deleteTrainingPlan(Integer planId, String username) {

      WorkoutPlan plan = findOwnedPlan(planId, username);

      List<Workout> workouts =
              workoutRepository.findByWorkoutPlanId(plan.getId());

      for (Workout workout : workouts) {
         List<WorkoutExercise> workoutExercises =
                 workoutExerciseRepository.findByWorkoutId(workout.getId());

         workoutExerciseRepository.deleteAll(workoutExercises);
      }

      workoutRepository.deleteAll(workouts);
      workoutPlanRepository.delete(plan);
   }

   private WorkoutPlan findOwnedPlan(Integer planId, String username) {

      return workoutPlanRepository
              .findByIdAndUserUsername(planId, username)
              .orElseThrow(() ->
                      new ResourceNotFoundException(
                              "Training plan not found."
                      ));
   }

   private void validateProfile(FitnessProfile profile) {

      if (profile.getTrainingDays() == null
              || profile.getTrainingDays() < 1
              || profile.getTrainingDays() > 7) {

         throw new IllegalStateException(
                 "Training days in the fitness profile must be between 1 and 7."
         );
      }

      if (profile.getFitnessGoal() == null
              || profile.getActivityLevel() == null) {

         throw new IllegalStateException(
                 "Fitness goal and activity level must be defined in the profile."
         );
      }

      if (profile.getExperienceLevel() == null
              || profile.getExperienceLevel().isBlank()) {

         throw new IllegalStateException(
                 "Experience level must be defined in the profile."
         );
      }
   }

   private String buildPrompt(
           FitnessProfile profile,
           List<Exercise> exercises,
           String additionalInstructions
   ) {

      String exerciseCatalog = exercises.stream()
              .map(exercise ->
                      "ID: " + exercise.getId()
                              + ", Name: " + exercise.getName()
                              + ", Muscle group: " + exercise.getMuscleGroup()
                              + ", Equipment: " + exercise.getEquipment()
                              + ", Description: " + exercise.getDescription()
                              + ", GIF URL: " + exercise.getGifUrl()
              )
              .collect(Collectors.joining("\n"));

      String instructions =
              additionalInstructions == null
                      || additionalInstructions.isBlank()
                      ? "No additional instructions."
                      : additionalInstructions.trim();

      return """
                You are an experienced and responsible fitness coach.

                Your task is to generate a personalized weekly workout plan.

                USER FITNESS PROFILE:
                Experience level: %s
                Activity level: %s
                Fitness goal: %s
                Training days per week: %d
                Age: %s
                Gender: %s
                Height in cm: %s
                Weight in kg: %s

                ADDITIONAL USER INSTRUCTIONS:
                %s

                AVAILABLE EXERCISE CATALOG:
                %s

                STRICT RULES:
                1. You MUST select exercises only from the provided catalog.
                2. Never invent an exercise.
                3. Every exercise must use the exact ID from the catalog.
                4. Generate exactly %d workouts, one for each training day.
                5. Each workout must contain between 3 and 8 exercises.
                6. Every exercise must have between 1 and 10 sets.
                7. Every exercise must have between 1 and 30 repetitions.
                8. Use the user's experience level and fitness goal.
                9. Distribute muscle groups sensibly across the week.
                10. Do not include rest days as workouts.
                11. Do not include explanations outside the JSON.
                12. Do not use Markdown code fences.
                13. Every selected exercise MUST have a non-empty GIF URL.
                14. Never invent exercise IDs, names, or GIF URLs.
                15. Return the exact exercise IDs from the catalog.
                16. You may ONLY select exercises from the provided exercise catalog.

                RESPONSE FORMAT:
                Return ONLY valid JSON in exactly this structure:

                {
                  "name": "Plan name",
                  "workouts": [
                    {
                      "name": "Workout name",
                      "day": "Monday",
                      "exercises": [
                        {
                          "exerciseId": 1,
                          "sets": 3,
                          "reps": 10
                        }
                      ]
                    }
                  ]
                }

                The workouts array must contain exactly %d elements.
                """.formatted(
              profile.getExperienceLevel(),
              profile.getActivityLevel().name(),
              profile.getFitnessGoal().name(),
              profile.getTrainingDays(),
              profile.getAge() == null ? "Not specified" : profile.getAge(),
              profile.getGender() == null
                      ? "Not specified"
                      : profile.getGender().name(),
              profile.getHeightCm() == null
                      ? "Not specified"
                      : profile.getHeightCm(),
              profile.getWeightKg() == null
                      ? "Not specified"
                      : profile.getWeightKg(),
              instructions,
              exerciseCatalog,
              profile.getTrainingDays(),
              profile.getTrainingDays()
      );
   }

   private GeneratedTrainingPlan parseGeneratedPlan(String aiResponse) {

      String json = aiResponse.trim();

      // Remove Markdown code fences if Gemini unexpectedly adds them.
      if (json.startsWith("```")) {
         json = json.replaceFirst("^```(?:json)?\\s*", "");
         json = json.replaceFirst("\\s*```$", "");
      }

      try {
         return objectMapper.readValue(
                 json,
                 GeneratedTrainingPlan.class
         );

      } catch (JsonProcessingException ex) {
         throw new IllegalStateException(
                 "Gemini returned invalid training plan JSON.",
                 ex
         );
      }
   }

   private void validateGeneratedPlan(
           GeneratedTrainingPlan plan,
           Integer expectedTrainingDays,
           List<Exercise> availableExercises
   ) {

      if (plan == null
              || plan.name() == null
              || plan.name().isBlank()
              || plan.workouts() == null) {

         throw new IllegalStateException(
                 "Gemini returned an incomplete training plan."
         );
      }

      if (plan.workouts().size() != expectedTrainingDays) {
         throw new IllegalStateException(
                 "Gemini returned an incorrect number of workouts."
         );
      }

      Map<Integer, Exercise> exerciseMap = availableExercises.stream()
              .collect(Collectors.toMap(
                      Exercise::getId,
                      Function.identity()
              ));

      Set<String> usedDays = new HashSet<>();

      for (GeneratedWorkout workout : plan.workouts()) {

         if (workout == null
                 || workout.name() == null
                 || workout.name().isBlank()
                 || workout.day() == null
                 || workout.day().isBlank()
                 || workout.exercises() == null) {

            throw new IllegalStateException(
                    "Gemini returned an incomplete workout."
            );
         }

         if (!usedDays.add(workout.day().trim().toLowerCase())) {
            throw new IllegalStateException(
                    "Gemini returned duplicate workout days."
            );
         }

         if (workout.exercises().size() < 3
                 || workout.exercises().size() > 8) {

            throw new IllegalStateException(
                    "Each workout must contain between 3 and 8 exercises."
            );
         }

         Set<Integer> usedExerciseIds = new HashSet<>();

         for (GeneratedExercise generatedExercise : workout.exercises()) {

            if (generatedExercise == null
                    || generatedExercise.exerciseId() == null) {

               throw new IllegalStateException(
                       "Gemini returned an exercise without an ID."
               );
            }

            Integer exerciseId = generatedExercise.exerciseId();

            if (!exerciseMap.containsKey(exerciseId)) {
               throw new IllegalStateException(
                       "Gemini selected an exercise that does not exist: "
                               + exerciseId
               );
            }

            if (!usedExerciseIds.add(exerciseId)) {
               throw new IllegalStateException(
                       "Gemini returned the same exercise more than once in a workout."
               );
            }

            Integer sets = generatedExercise.sets();
            Integer reps = generatedExercise.reps();

            if (sets == null || sets < 1 || sets > 10) {
               throw new IllegalStateException(
                       "Exercise sets must be between 1 and 10."
               );
            }

            if (reps == null || reps < 1 || reps > 30) {
               throw new IllegalStateException(
                       "Exercise repetitions must be between 1 and 30."
               );
            }
         }
      }
   }

   private TrainingPlanResponse getGeneratedPlanResponse(
           GeneratedTrainingPlan generatedPlan,
           List<Exercise> availableExercises
   ) {
      Map<Integer, Exercise> exerciseMap = availableExercises.stream()
              .collect(Collectors.toMap(Exercise::getId, Function.identity()));

      List<WorkoutResponse> workouts = generatedPlan.workouts().stream()
              .map(workout -> new WorkoutResponse(
                      null,
                      workout.name(),
                      workout.day(),
                      workout.exercises().stream()
                              .map(item -> {
                                 Exercise exercise = exerciseMap.get(item.exerciseId());
                                 return new WorkoutExerciseResponse(
                                         null,
                                         exercise.getId(),
                                         exercise.getName(),
                                         exercise.getMuscleGroup(),
                                         exercise.getEquipment(),
                                         exercise.getGifUrl(),
                                         item.sets(),
                                         item.reps()
                                 );
                              })
                              .toList()
              ))
              .toList();

      return new TrainingPlanResponse(null, generatedPlan.name(), null, workouts);
   }

   private WorkoutPlan savePlan(
           User user,
           GeneratedTrainingPlan generatedPlan
   ) {

      WorkoutPlan plan = new WorkoutPlan();
      plan.setUser(user);
      plan.setName(generatedPlan.name().trim());
      plan.setUserGenerated(true);

      WorkoutPlan savedPlan = workoutPlanRepository.save(plan);

      for (GeneratedWorkout generatedWorkout : generatedPlan.workouts()) {

         Workout workout = new Workout();
         workout.setWorkoutPlan(savedPlan);
         workout.setName(generatedWorkout.name().trim());
         workout.setDay(generatedWorkout.day().trim());

         Workout savedWorkout = workoutRepository.save(workout);

         for (GeneratedExercise generatedExercise
                 : generatedWorkout.exercises()) {

            Exercise exercise = exerciseRepository
                    .findById(generatedExercise.exerciseId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Exercise not found: "
                                            + generatedExercise.exerciseId()
                            ));

            WorkoutExercise workoutExercise = new WorkoutExercise();
            workoutExercise.setWorkout(savedWorkout);
            workoutExercise.setExercise(exercise);
            workoutExercise.setSets(generatedExercise.sets());
            workoutExercise.setReps(generatedExercise.reps());

            workoutExerciseRepository.save(workoutExercise);
         }
      }

      return savedPlan;
   }

   private TrainingPlanResponse getPlanResponse(
           Integer planId,
           String username
   ) {

      WorkoutPlan plan = findOwnedPlan(planId, username);

      List<WorkoutResponse> workoutResponses =
              workoutRepository.findByWorkoutPlanId(planId)
                      .stream()
                      .map(workout -> {

                         List<WorkoutExerciseResponse> exerciseResponses =
                                 workoutExerciseRepository
                                         .findByWorkoutId(workout.getId())
                                         .stream()
                                         .map(item ->
                                                 new WorkoutExerciseResponse(
                                                         item.getId(),
                                                         item.getExercise().getId(),
                                                         item.getExercise().getName(),
                                                         item.getExercise().getMuscleGroup(),
                                                         item.getExercise().getEquipment(),
                                                         item.getExercise().getGifUrl(),
                                                         item.getSets(),
                                                         item.getReps()
                                                 )
                                         )
                                         .toList();

                         return new WorkoutResponse(
                                 workout.getId(),
                                 workout.getName(),
                                 workout.getDay(),
                                 exerciseResponses
                         );
                      })
                      .toList();

      return new TrainingPlanResponse(
              plan.getId(),
              plan.getName(),
              plan.getCreatedAt(),
              workoutResponses
      );
   }
}
