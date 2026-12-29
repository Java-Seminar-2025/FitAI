
package com.fitai.fitai.controller;

import com.fitai.fitai.dto.ai.GenerateTrainingRequest;
import com.fitai.fitai.dto.ai.TrainingPlanResponse;
import com.fitai.fitai.service.AITrainingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai/training-plans")
@RequiredArgsConstructor
public class AITrainingController {

   private final AITrainingService aiTrainingService;

   /**
    * Generates and saves a personalized training plan.
    */
   @PostMapping("/generate")
   public ResponseEntity<TrainingPlanResponse> generateTrainingPlan(
           @Valid @RequestBody GenerateTrainingRequest request,
           Principal principal
   ) {

      TrainingPlanResponse response =
              aiTrainingService.generateTrainingPlan(
                      principal.getName(),
                      request.additionalInstructions()
              );

      return ResponseEntity
              .status(HttpStatus.CREATED)
              .body(response);
   }

   /**
    * Returns all training plans belonging to the logged-in user.
    */
   @GetMapping
   public ResponseEntity<List<TrainingPlanResponse>> getTrainingPlans(
           Principal principal
   ) {

      return ResponseEntity.ok(
              aiTrainingService.getTrainingPlans(principal.getName())
      );
   }

   /**
    * Returns details of one training plan.
    */
   @GetMapping("/{id}")
   public ResponseEntity<TrainingPlanResponse> getTrainingPlan(
           @PathVariable Integer id,
           Principal principal
   ) {

      return ResponseEntity.ok(
              aiTrainingService.getTrainingPlan(
                      id,
                      principal.getName()
              )
      );
   }

   /**
    * Deletes one training plan.
    */
   @DeleteMapping("/{id}")
   public ResponseEntity<Map<String, String>> deleteTrainingPlan(
           @PathVariable Integer id,
           Principal principal
   ) {

      aiTrainingService.deleteTrainingPlan(
              id,
              principal.getName()
      );

      return ResponseEntity.ok(
              Map.of("message", "Training plan deleted successfully.")
      );
   }
}
