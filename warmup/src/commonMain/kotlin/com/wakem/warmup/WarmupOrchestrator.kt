package com.wakem.warmup

import com.wakem.core.WarmupPlan
import kotlinx.coroutines.flow.Flow

sealed class WarmupEvent {
    data class ModelLoading(val model: String) : WarmupEvent()
    data class ModelLoaded(val model: String) : WarmupEvent()
    data class PrimingPrompt(val prompt: String) : WarmupEvent()
    data class PromptCompleted(val prompt: String) : WarmupEvent()
    data class Error(val message: String) : WarmupEvent()
    data class Deferred(val reason: String) : WarmupEvent()
    object Completed : WarmupEvent()
}

interface WarmupOrchestrator {
    fun execute(
        plan: WarmupPlan,
        limits: com.wakem.core.ResourceLimits? = null,
        force: Boolean = false
    ): Flow<WarmupEvent>
}
