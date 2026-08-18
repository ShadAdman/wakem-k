package com.wakem.warmup

import com.wakem.core.ResourceLimits
import com.wakem.core.WarmupPlan
import com.wakem.platform.getPlatform
import com.wakem.runtime.AIRuntime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class WarmupOrchestratorImpl(
    private val runtime: AIRuntime,
    private val platform: com.wakem.platform.Platform = getPlatform()
) : WarmupOrchestrator {
    override fun execute(
        plan: WarmupPlan,
        limits: ResourceLimits?,
        force: Boolean
    ): Flow<WarmupEvent> = flow {
        if (!force && limits != null) {
            val resources = platform.resourceChecker.checkResources()
            val reasons = mutableListOf<String>()

            if (resources.cpuLoadPercent > limits.maxCpuLoadPercent) {
                reasons.add("CPU load too high: ${resources.cpuLoadPercent.toInt()}% (limit: ${limits.maxCpuLoadPercent}%)")
            }
            if (resources.availableMemoryMb < limits.minAvailableMemoryMb) {
                reasons.add("Not enough memory: ${resources.availableMemoryMb}MB available (limit: ${limits.minAvailableMemoryMb}MB)")
            }

            if (reasons.isNotEmpty()) {
                emit(WarmupEvent.Deferred(reasons.joinToString("; ")))
                return@flow
            }
        }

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
                runtime.predict(com.wakem.core.Prompt(id = "warmup", text = promptText))
                emit(WarmupEvent.PromptCompleted(promptText))
            } catch (e: Exception) {
                emit(WarmupEvent.Error("Failed to run priming prompt: ${e.message}"))
            }
        }

        emit(WarmupEvent.Completed)
    }
}
