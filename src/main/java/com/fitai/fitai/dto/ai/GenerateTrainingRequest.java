
package com.fitai.fitai.dto.ai;

import jakarta.validation.constraints.Size;

public record GenerateTrainingRequest(

        @Size(
                max = 500,
                message = "Additional instructions cannot exceed 500 characters."
        )
        String additionalInstructions

) {
}
