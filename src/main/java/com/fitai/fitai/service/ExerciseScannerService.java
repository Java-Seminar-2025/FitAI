package com.fitai.fitai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fitai.fitai.dto.ExerciseCatalogItem;
import com.fitai.fitai.dto.ExerciseScanResponse;
import com.fitai.fitai.repository.ExerciseRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.databind.JsonNode;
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
    public ExerciseScanResponse scanExerciseImage(MultipartFile image)throws IOException{
        if (apiKey==null || apiKey.isBlank()){
            throw new IllegalStateException("GEMINI_API_KEY is not configured");
        }
        String base64Image= Base64.getEncoder().encodeToString(image.getBytes());
        String mimeType;
        if (image.getContentType()!=null && !image.getContentType().isBlank()){
            mimeType=image.getContentType();
        }else{
            mimeType="image/jpeg";
        }
        List<ExerciseCatalogItem> catalog=exerciseRepository.findAll().stream().map(
                ex-> new ExerciseCatalogItem(ex.getId(),ex.getName())).toList();
        String prompt= """
                Analyze this gym image (equipment or person performing an exercise).
                    Identify the exercise and match it to the provided database catalog.
                    Database exercises:%s
                                Rules:
                                - If the exercise matches an entry in the catalog, set matchedExerciseId to its exact id.
                                - If the image is not gym equipment or an exercise, set validFitnessImage to false and matchedExerciseId to null.
      - If recognized but not in the catalog, set matchedExerciseId to null 
      and provide a standard English name in detectedName.""".formatted(objectMapper.writeValueAsString(catalog));

        GeminiGenerateContentRequest requestBody=new GeminiGenerateContentRequest(
                List.of(
                        new GeminiGenerateContentRequest.Content(
                                "user",List.of(
                                        new GeminiGenerateContentRequest.Part(
                                                new GeminiGenerateContentRequest.InlineData(mimeType,base64Image),null
                                        ),
                                        new GeminiGenerateContentRequest.Part(null,prompt)
                        )
                        )
                ),new GeminiGenerateContentRequest.GenerationConfig(
                        "application/json",
                new GeminiGenerateContentRequest.ResponseSchema(
                        "OBJECT",Map.of(
                        "validFitnessImage", new GeminiGenerateContentRequest.SchemaProperty("BOOLEAN",null),
                        "matchedExerciseId",new GeminiGenerateContentRequest.SchemaProperty("INTEGER",true),
                        "detectedName", new GeminiGenerateContentRequest.SchemaProperty("STRING",null),
                        "confidence", new GeminiGenerateContentRequest.SchemaProperty("NUMBER",null)
                ),List.of(
                        "validFitnessImage",
                        "matchedExerciseId",
                        "detectedName",
                        "confidence"
                )
                )
        )
        );

        String rawResponse=restClient.post()
                .uri(apiUrl)
                .header("x-goog-api-key",apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);
        JsonNode root=objectMapper.readTree(rawResponse);
        String jsonText=root.path("candidates").get(0)
                .path("content").path("parts").get(0)
                .path("text").asText();
        JsonNode aiResult=objectMapper.readTree(jsonText);
        boolean validImage=aiResult.path("validFitnessImage").asBoolean(false);
        String detectedName=aiResult.path("detectedName").asText("");
        double confidence=aiResult.path("confidence").asDouble(0.0);
        JsonNode matchedNode=aiResult.path("matchedExerciseId");
        Integer matchedId;
        if (matchedNode.isMissingNode() || matchedNode.isNull()){
            matchedId=null;
        }else{
            matchedId= matchedNode.asInt();
        }
        if (matchedId!=null){
            return exerciseRepository.findById(matchedId).map(
                    ex->new ExerciseScanResponse(
                            validImage,
                            ex.getId(),
                            ex.getName(),
                            ex.getGifUrl(),
                            detectedName,
                            confidence
                    )
            ).orElseGet(()->new ExerciseScanResponse(
                    validImage,
                    null,
                    null,
                    null,
                    detectedName,
                    confidence
            ));
        }
        return new ExerciseScanResponse(
                validImage,
                null,
                null,
                null,
                detectedName,
                confidence
        );
    }

    private record GeminiGenerateContentRequest(
            List<Content> contents,
            GenerationConfig generationConfig
    ) {
        private record Content(
                String role,
                List<Part> parts
        ) {}
        @JsonInclude(JsonInclude.Include.NON_NULL)
        private record Part(
                InlineData inlineData,
                String text
        ) {}

        private record InlineData(
                String mimeType,
                String data
        ) {}

        private record GenerationConfig(
                String responseMimeType,
                ResponseSchema responseSchema
        ) {}

        private record ResponseSchema(
                String type,
                Map<String, SchemaProperty> properties,
                List<String> required
        ) {}
        @JsonInclude(JsonInclude.Include.NON_NULL)
        private record SchemaProperty(
                String type,
                Boolean nullable
        ) {}
    }

}
