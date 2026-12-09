package com.fitai.fitai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitai.fitai.repository.ExerciseRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class ExerciseScannerService {
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final ExerciseRepository exerciseRepository;
    private final String apiKey;
    private final String apiUrl;
    public ExerciseScannerService(
            ObjectMapper objectMapper,
            ExerciseRepository exerciseRepository,
            @Value("${gemini.api.key:}") String apiKey,
            @Value("${gemini.api.url}") String apiUrl
    ){
        this.restClient=RestClient.create();
        this.objectMapper=objectMapper;
        this.exerciseRepository=exerciseRepository;
        this.apiKey=apiKey;
        this.apiUrl=apiUrl;
    }
}
