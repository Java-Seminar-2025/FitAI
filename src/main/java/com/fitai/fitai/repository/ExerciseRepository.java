package com.fitai.fitai.repository;

import com.fitai.fitai.model.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExerciseRepository extends JpaRepository<Exercise, Integer> {
    List<Exercise> findByMuscleGroupIgnoreCase(String muscleGroup);
    List<Exercise> findByNameContainingIgnoreCase(String name);
    List<Exercise> findByMuscleGroupIgnoreCaseAndNameContainingIgnoreCase(String muscleGroup, String name);
}
