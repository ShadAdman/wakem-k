package com.warmly.warmup

import com.warmly.core.Prediction
import com.warmly.core.Prompt
import com.warmly.core.WarmupPlan
import com.warmly.runtime.AIRuntime
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MockAIRuntime : AIRuntime {
    var warmupCalled = false
    override suspend fun checkHealth(): Boolean = true
    override suspend fun listModels(): List<String> = listOf("mock-model")
    override suspend fun warmup(model: String, keepAlive: String, wait: Boolean): Boolean {
        warmupCalled = true
        return true
    }
    override suspend fun predict(prompt: Prompt): Prediction = Prediction("1", prompt.id, "ok", 0L)
}

class WarmupOrchestratorTest {
    @Test
    fun testOrchestrationFlow() = runTest {
        val mockRuntime = MockAIRuntime()
        val orchestrator = WarmupOrchestratorImpl(mockRuntime)
        val plan = WarmupPlan(
            id = "plan1", 
            projectId = "p1", 
            modelsToLoad = listOf("model1"), 
            primingPrompts = listOf("brief me")
        )

        val events = orchestrator.execute(plan).toList()
        
        assertTrue(events.any { it is WarmupEvent.ModelLoading })
        assertTrue(events.any { it is WarmupEvent.ModelLoaded })
        assertTrue(events.any { it is WarmupEvent.PrimingPrompt })
        assertTrue(events.any { it is WarmupEvent.PromptCompleted })
        assertEquals(WarmupEvent.Completed, events.last())
        assertTrue(mockRuntime.warmupCalled)
    }
}
