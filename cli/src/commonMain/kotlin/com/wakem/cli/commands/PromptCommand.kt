package com.wakem.cli.commands

import com.wakem.config.ConfigServiceImpl
import com.wakem.project.ProjectManagerImpl
import com.wakem.prompts.PromptManagerImpl

fun handlePromptCommands(args: List<String>) {
    if (args.isEmpty()) {
        println("Usage: wakem prompt [add|list|delete]")
        return
    }

    val configService = ConfigServiceImpl()
    val projectManager = ProjectManagerImpl()
    val promptManager = PromptManagerImpl()

    val config = configService.getConfig()
    val projectName = config.activeProjectId
    if (projectName == null) {
        println("Error: No active project selected.")
        return
    }

    val project = projectManager.getProject(projectName)
    if (project == null) {
        println("Error: Project '$projectName' not found.")
        return
    }

    when (val subCommand = args[0]) {
        "add" -> {
            if (args.size < 2) {
                println("Usage: wakem prompt add \"your prompt text\"")
                return
            }
            val text = args.drop(1).joinToString(" ")
            val prompt = promptManager.addPrompt(project, text)
            println("Prompt added (ID: ${prompt.id}) to project '$projectName'.")
        }
        "list" -> {
            val prompts = promptManager.listPrompts(project)
            if (prompts.isEmpty()) {
                println("No prompts found for project '$projectName'.")
            } else {
                println("Prompts for '$projectName':")
                prompts.forEach { println("[${it.id}] ${it.text}") }
            }
        }
        "delete" -> {
            if (args.size < 2) {
                println("Usage: wakem prompt delete <id>")
                return
            }
            val id = args[1]
            promptManager.deletePrompt(project, id)
            println("Prompt '$id' deleted (if it existed).")
        }
        else -> println("Unknown prompt subcommand: $subCommand")
    }
}
