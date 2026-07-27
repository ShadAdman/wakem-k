package com.warmly.warmup

import com.warmly.core.WarmupPlan
import kotlinx.coroutines.flow.Flow

sealed class WarmupEvent {
    data class ModelLoading(val model: String) : WarmupEvent()
    data class ModelLoaded(val model: String) : WarmupEvent()
    data class PrimingPrompt(val prompt: String) : WarmupEvent()
    data class PromptCompleted(val prompt: String) : WarmupEvent()
    data class Error(val message: String) : WarmupEvent()
    object Completed : WarmupEvent()
}

interface WarmupOrchestrator {
    fun execute(plan: WarmupPlan): Flow<WarmupEvent>
}
