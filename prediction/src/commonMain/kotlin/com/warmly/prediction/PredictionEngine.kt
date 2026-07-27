package com.warmly.prediction

import com.warmly.core.Prompt
import com.warmly.core.Prediction
import com.warmly.runtime.AIRuntime

interface PredictionEngine {
    suspend fun execute(prompt: Prompt, runtime: AIRuntime): Prediction
}

class DefaultPredictionEngine : PredictionEngine {
    override suspend fun execute(prompt: Prompt, runtime: AIRuntime): Prediction {
        return runtime.predict(prompt)
    }
}
