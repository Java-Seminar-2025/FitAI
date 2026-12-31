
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

      if (prompt == null || prompt.isBlank()) {
         throw new IllegalArgumentException(
                 "Gemini prompt cannot be empty."
         );
      }

      try {
         GenerateContentResponse response =
                 geminiClient.models.generateContent(
                         MODEL,
                         prompt,
                         null
                 );

         String responseText = response.text();

         if (responseText == null || responseText.isBlank()) {
            throw new IllegalStateException(
                    "Gemini returned an empty response."
            );
         }

         return responseText.trim();

      } catch (IllegalArgumentException | IllegalStateException ex) {
         throw ex;

      } catch (Exception ex) {
         throw new IllegalStateException(
                 "Failed to communicate with Gemini API.",
                 ex
         );
      }
   }
}
