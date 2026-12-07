package com.fitai.fitai.service;

import com.fitai.fitai.model.Exercise;
import com.fitai.fitai.repository.ExerciseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;

    public List<Exercise> getExercises(String muscleGroup, String search) {
        boolean hasGroup = muscleGroup != null && !muscleGroup.isBlank() && !muscleGroup.equalsIgnoreCase("ALL");
        boolean hasSearch = search != null && !search.isBlank();

        if (hasGroup && hasSearch) {
            return exerciseRepository.findByMuscleGroupIgnoreCaseAndNameContainingIgnoreCase(
                    muscleGroup.trim(), search.trim()
            );
        }
        if (hasGroup) {
            return exerciseRepository.findByMuscleGroupIgnoreCase(muscleGroup.trim());
        }
        if (hasSearch) {
            return exerciseRepository.findByNameContainingIgnoreCase(search.trim());
        }
        return exerciseRepository.findAll();
    }

    public Exercise getExerciseById(Integer id) {
        return exerciseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Exercise not found"));
    }
}
