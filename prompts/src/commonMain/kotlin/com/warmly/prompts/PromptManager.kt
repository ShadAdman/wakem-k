package com.warmly.prompts

import com.warmly.core.Prompt

interface PromptManager {
    fun addPrompt(text: String): Prompt
    fun getPrompt(id: String): Prompt?
    fun listPrompts(): List<Prompt>
}
