package com.warmly.core

import kotlinx.serialization.Serializable

@Serializable
data class GlobalConfig(
    val activeProjectId: String? = null,
    val settings: Map<String, String> = emptyMap()
)
