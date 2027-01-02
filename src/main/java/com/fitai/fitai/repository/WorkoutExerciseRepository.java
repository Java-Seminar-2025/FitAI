package com.fitai.fitai.repository;

import com.fitai.fitai.model.WorkoutExercise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkoutExerciseRepository
        extends JpaRepository<WorkoutExercise, Integer> {

   List<WorkoutExercise> findByWorkoutId(Integer workoutId);
}