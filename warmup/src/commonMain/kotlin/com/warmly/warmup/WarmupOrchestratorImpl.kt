package com.warmly.warmup

import com.warmly.core.WarmupPlan
import com.warmly.runtime.AIRuntime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class WarmupOrchestratorImpl(private val runtime: AIRuntime) : WarmupOrchestrator {
    override fun execute(plan: WarmupPlan): Flow<WarmupEvent> = flow {
        // 1. Load models
        for (model in plan.modelsToLoad) {
            emit(WarmupEvent.ModelLoading(model))
            if (runtime.warmup(model)) {
                emit(WarmupEvent.ModelLoaded(model))
            } else {
                emit(WarmupEvent.Error("Failed to load model: $model"))
            }
        }

        // 2. Run priming prompts
        for (promptText in plan.primingPrompts) {
            emit(WarmupEvent.PrimingPrompt(promptText))
            // We use predict() here just to send the prompt to the model.
            // In a real scenario, this is where we "brief" the model.
            // Using a simple placeholder for now.
            try {
                // Simplified: just trigger a minimal generation to "warm" the context
                // In Phase 7.2 we saw predict(prompt) returns Prediction.
                // We'll use a dummy prompt object.
                runtime.predict(com.warmly.core.Prompt(id = "warmup", text = promptText))
                emit(WarmupEvent.PromptCompleted(promptText))
            } catch (e: Exception) {
                emit(WarmupEvent.Error("Failed to run priming prompt: ${e.message}"))
            }
        }

        emit(WarmupEvent.Completed)
    }
}
