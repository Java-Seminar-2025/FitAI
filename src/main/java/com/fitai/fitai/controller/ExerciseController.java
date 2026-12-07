package com.fitai.fitai.controller;

import com.fitai.fitai.model.Exercise;
import com.fitai.fitai.service.ExerciseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exercises")
@RequiredArgsConstructor
public class ExerciseController {

    private final ExerciseService exerciseService;

    @GetMapping
    public List<Exercise> getExercises(
            @RequestParam(required = false) String muscleGroup,
            @RequestParam(required = false) String search
    ) {
        return exerciseService.getExercises(muscleGroup, search);
    }

    @GetMapping("/{id}")
    public Exercise getExerciseById(@PathVariable Integer id) {
        return exerciseService.getExerciseById(id);
    }
}
