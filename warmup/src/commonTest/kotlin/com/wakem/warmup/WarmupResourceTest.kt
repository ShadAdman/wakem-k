package com.wakem.warmup

import com.wakem.core.ResourceLimits
import com.wakem.core.WarmupPlan
import com.wakem.platform.Platform
import com.wakem.platform.SystemResourceChecker
import com.wakem.platform.SystemResources
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertTrue

class MockResourceChecker(var resources: SystemResources) : SystemResourceChecker {
    override fun checkResources(): SystemResources = resources
}

class MockPlatform(override val resourceChecker: SystemResourceChecker) : Platform {
    override val name: String = "Mock"
    override val version: String = "1.0"
    override val wakemDir: String = "/tmp"
    override fun executeCommand(command: String): String? = null
    override fun getCurrentTimeMillis(): Long = 0L
}

class WarmupResourceTest {
    @Test
    fun testDeferredOnHighCpu() = runTest {
        val runtime = MockAIRuntime()
        val checker = MockResourceChecker(SystemResources(90.0, 4096, 8192))
        val platform = MockPlatform(checker)
        val orchestrator = WarmupOrchestratorImpl(runtime, platform)
        
        val plan = WarmupPlan("p1", "proj1", listOf("m1"), emptyList())
        val limits = ResourceLimits(maxCpuLoadPercent = 80)
        
        val events = orchestrator.execute(plan, limits = limits).toList()
        
        assertTrue(events.any { it is WarmupEvent.Deferred && it.reason.contains("CPU load too high") })
        assertTrue(events.none { it is WarmupEvent.ModelLoading })
    }

    @Test
    fun testDeferredOnLowMemory() = runTest {
        val runtime = MockAIRuntime()
        val checker = MockResourceChecker(SystemResources(10.0, 512, 8192))
        val platform = MockPlatform(checker)
        val orchestrator = WarmupOrchestratorImpl(runtime, platform)
        
        val plan = WarmupPlan("p1", "proj1", listOf("m1"), emptyList())
        val limits = ResourceLimits(minAvailableMemoryMb = 1024)
        
        val events = orchestrator.execute(plan, limits = limits).toList()
        
        assertTrue(events.any { it is WarmupEvent.Deferred && it.reason.contains("Not enough memory") })
    }

    @Test
    fun testForceOverridesLimits() = runTest {
        val runtime = MockAIRuntime()
        val checker = MockResourceChecker(SystemResources(95.0, 128, 8192))
        val platform = MockPlatform(checker)
        val orchestrator = WarmupOrchestratorImpl(runtime, platform)
        
        val plan = WarmupPlan("p1", "proj1", listOf("m1"), emptyList())
        val limits = ResourceLimits(maxCpuLoadPercent = 50, minAvailableMemoryMb = 2048)
        
        val events = orchestrator.execute(plan, limits = limits, force = true).toList()
        
        assertTrue(events.any { it is WarmupEvent.ModelLoading })
    }
}
