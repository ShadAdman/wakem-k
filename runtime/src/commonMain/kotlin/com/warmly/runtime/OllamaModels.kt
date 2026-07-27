package com.warmly.runtime

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class OllamaVersion(val version: String)

@Serializable
data class OllamaTags(val models: List<OllamaModel>)

@Serializable
data class OllamaModel(val name: String)

@Serializable
data class OllamaGenerateRequest(
    val model: String,
    val prompt: String = "",
    val stream: Boolean = false,
    val keep_alive: JsonElement? = null
)
