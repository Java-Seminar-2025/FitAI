package com.fitai.fitai.repository;

import com.fitai.fitai.model.Workout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkoutRepository
        extends JpaRepository<Workout, Integer> {

   List<Workout> findByWorkoutPlanId(Integer planId);
}