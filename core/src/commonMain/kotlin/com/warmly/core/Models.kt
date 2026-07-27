package com.warmly.core

import kotlinx.serialization.Serializable

@Serializable
enum class RuntimeType {
    OLLAMA
}

@Serializable
data class Project(
    val id: String,
    val name: String,
    val description: String = "",
    val sourcePath: String? = null,
    val skillPath: String? = null,
    val runtimeType: RuntimeType = RuntimeType.OLLAMA,
    val targetModels: List<String> = emptyList()
)

@Serializable
data class Skill(
    val id: String,
    val name: String,
    val description: String,
    val content: String
)

@Serializable
data class Prompt(
    val id: String,
    val text: String,
    val timestamp: Long = 0L
)

@Serializable
data class Prediction(
    val id: String,
    val promptId: String,
    val result: String,
    val timestamp: Long
)

@Serializable
data class WarmupPlan(
    val id: String,
    val projectId: String,
    val skills: List<Skill>,
    val prompts: List<Prompt>
)
