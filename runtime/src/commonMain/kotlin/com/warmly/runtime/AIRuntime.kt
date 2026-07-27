package com.warmly.runtime

import com.warmly.core.Prompt
import com.warmly.core.Prediction

interface AIRuntime {
    suspend fun checkHealth(): Boolean
    suspend fun listModels(): List<String>
    suspend fun warmup(model: String): Boolean
    suspend fun predict(prompt: Prompt): Prediction // Keep for prediction engine compatibility
}

class OllamaRuntime : AIRuntime {
    override suspend fun checkHealth(): Boolean {
        return true
    }

    override suspend fun listModels(): List<String> {
        return listOf("qwen2.5-coder", "llama3.1")
    }

    override suspend fun warmup(model: String): Boolean {
        return true
    }

    override suspend fun predict(prompt: Prompt): Prediction {
        return Prediction(
            id = "pred_001",
            promptId = prompt.id,
            result = "Ollama prediction for: ${prompt.text}",
            timestamp = 0L
        )
    }
}
