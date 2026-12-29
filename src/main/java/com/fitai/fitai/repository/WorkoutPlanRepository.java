package com.fitai.fitai.repository;

import com.fitai.fitai.model.WorkoutPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkoutPlanRepository
        extends JpaRepository<WorkoutPlan, Integer> {

   List<WorkoutPlan> findByUserUsername(String username);

   Optional<WorkoutPlan> findByIdAndUserUsername(
           Integer id,
           String username
   );
}