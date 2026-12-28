
package com.fitai.fitai.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import org.springframework.stereotype.Service;

@Service
public class GeminiService {

   private static final String MODEL = "gemini-3.5-flash-lite";

   private final Client geminiClient;

   public GeminiService(Client geminiClient) {
      this.geminiClient = geminiClient;
   }

   public String generateContent(String prompt) {

      GenerateContentResponse response =
              geminiClient.models.generateContent(
                      MODEL,
                      prompt,
                      null
              );

      return response.text();
   }
}
