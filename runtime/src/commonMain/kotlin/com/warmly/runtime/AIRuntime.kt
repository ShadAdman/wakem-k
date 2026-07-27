package com.warmly.runtime

import com.warmly.core.Prompt
import com.warmly.core.Prediction

interface AIRuntime {
    suspend fun predict(prompt: Prompt): Prediction
}

class OllamaRuntime : AIRuntime {
    override suspend fun predict(prompt: Prompt): Prediction {
        // Placeholder for Ollama implementation
        return Prediction(
            id = "pred_001",
            promptId = prompt.id,
            result = "Ollama prediction for: ${prompt.text}",
            timestamp = 0L
        )
    }
}
