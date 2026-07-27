package com.warmly.core

import kotlinx.serialization.Serializable

@Serializable
data class ProjectContext(
    val project: Project,
    val skills: List<Skill>,
    val prompts: List<Prompt>
)
