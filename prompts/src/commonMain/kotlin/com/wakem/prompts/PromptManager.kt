package com.wakem.prompts

import com.wakem.core.Project
import com.wakem.core.Prompt

interface PromptManager {
    fun addPrompt(project: Project, text: String): Prompt
    fun listPrompts(project: Project): List<Prompt>
    fun deletePrompt(project: Project, id: String)
}
