package com.warmly.core

data class Project(
    val id: String,
    val name: String,
    val path: String
)

data class Skill(
    val id: String,
    val name: String,
    val description: String,
    val content: String
)

data class Prompt(
    val id: String,
    val text: String
)

data class Prediction(
    val id: String,
    val promptId: String,
    val result: String,
    val timestamp: Long
)

data class WarmupPlan(
    val id: String,
    val projectId: String,
    val skills: List<Skill>,
    val prompts: List<Prompt>
)
