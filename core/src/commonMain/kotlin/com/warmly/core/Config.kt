package com.warmly.core

import kotlinx.serialization.Serializable

@Serializable
data class GlobalConfig(
    val activeProjectId: String? = null,
    val ollamaUrl: String = "http://localhost:11434",
    val daemonIntervalMinutes: Int = 5,
    val warmupCooldownMinutes: Int = 30,
    val settings: Map<String, String> = emptyMap()
)
