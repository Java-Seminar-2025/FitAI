package com.fitai.fitai.controller;

import com.fitai.fitai.dto.ExerciseScanResponse;
import com.fitai.fitai.service.ExerciseScannerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/tools")
@RequiredArgsConstructor
public class ExerciseScannerController {
    private final ExerciseScannerService exerciseScannerService;
    @PostMapping(value="/scan",consumes= MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ExerciseScanResponse> scanExercise(@RequestParam("image")MultipartFile image)throws IOException {
        if (image.isEmpty()){
            return ResponseEntity.badRequest().build();
        }
        ExerciseScanResponse response=exerciseScannerService.scanExerciseImage(image);
        return ResponseEntity.ok(response);
    }

}
