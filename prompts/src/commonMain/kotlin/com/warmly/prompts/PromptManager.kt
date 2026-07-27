package com.warmly.prompts

import com.warmly.core.Project
import com.warmly.core.Prompt

interface PromptManager {
    fun addPrompt(project: Project, text: String): Prompt
    fun listPrompts(project: Project): List<Prompt>
    fun deletePrompt(project: Project, id: String)
}
