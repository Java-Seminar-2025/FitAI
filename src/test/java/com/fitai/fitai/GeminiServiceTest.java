
package com.fitai.fitai;

import com.fitai.fitai.service.GeminiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest
class GeminiServiceTest {

   @Autowired
   private GeminiService geminiService;

   @Test
   void shouldGenerateResponseFromGemini() {

      String response = geminiService.generateContent(
              "Odgovori kratko na hrvatskom: Što je fitness?"
      );

      System.out.println("GEMINI ODGOVOR: " + response);

      assertNotNull(response);
      assertFalse(response.isBlank());
   }
}
