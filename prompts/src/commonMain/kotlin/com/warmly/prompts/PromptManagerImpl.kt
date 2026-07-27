package com.warmly.prompts

import com.warmly.core.Project
import com.warmly.core.Prompt
import com.warmly.platform.getPlatform
import com.warmly.storage.getStorageService
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.random.Random

class PromptManagerImpl : PromptManager {
    private val platform = getPlatform()
    private val storage = getStorageService()
    private val json = Json { ignoreUnknownKeys = true }
    
    private fun getPromptsPath(project: Project): String {
        return "${platform.warmlyDir}/projects/${project.name}/prompts.jsonl"
    }

    override fun addPrompt(project: Project, text: String): Prompt {
        val id = Random.nextInt(1000, 9999).toString() // Simple ID for now
        val prompt = Prompt(id = id, text = text, timestamp = 0L) // Placeholder timestamp
        val path = getPromptsPath(project)
        
        val line = json.encodeToString(prompt) + "\n"
        val existingContent = storage.load(path) ?: ""
        storage.save(path, existingContent + line)
        
        return prompt
    }

    override fun listPrompts(project: Project): List<Prompt> {
        val path = getPromptsPath(project)
        val content = storage.load(path) ?: return emptyList()
        
        return content.lines()
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                try {
                    json.decodeFromString<Prompt>(line)
                } catch (e: Exception) {
                    null
                }
            }
    }

    override fun deletePrompt(project: Project, id: String) {
        val path = getPromptsPath(project)
        val prompts = listPrompts(project)
        val updatedPrompts = prompts.filter { it.id != id }
        
        val newContent = updatedPrompts.joinToString("\n") { json.encodeToString(it) }
        storage.save(path, if (newContent.isEmpty()) "" else newContent + "\n")
    }
}
