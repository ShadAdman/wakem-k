package com.wakem.core

import kotlinx.serialization.Serializable

@Serializable
data class ResourceLimits(
    val maxCpuLoadPercent: Int = 80,
    val minAvailableMemoryMb: Int = 2048,
    val allowGpuUsage: Boolean = true,
    val maxAdditionalMemoryMb: Int = 4096
)

@Serializable
data class GlobalConfig(
    val activeProjectId: String? = null,
    val ollamaUrl: String = "http://localhost:11434",
    val daemonIntervalMinutes: Int = 5,
    val warmupCooldownMinutes: Int = 30,
    val resourceLimits: ResourceLimits = ResourceLimits(),
    val settings: Map<String, String> = emptyMap()
)
