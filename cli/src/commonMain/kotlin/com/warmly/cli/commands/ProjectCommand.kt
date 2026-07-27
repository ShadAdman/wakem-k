package com.warmly.cli.commands

import com.warmly.config.ConfigServiceImpl
import com.warmly.core.ProjectContext
import com.warmly.project.ProjectManagerImpl
import com.warmly.prompts.PromptManagerImpl
import com.warmly.skills.SkillLoaderImpl
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun handleProjectCommands(args: List<String>) {
    if (args.isEmpty()) {
        println("Usage: warmly project [create|list|use|delete|config-runtime|config-prediction|context]")
        return
    }

    val projectManager = ProjectManagerImpl()
    val configService = ConfigServiceImpl()
    val skillLoader = SkillLoaderImpl()
    val promptManager = PromptManagerImpl()

    when (val subCommand = args[0]) {
        "create" -> {
            if (args.size < 2) {
                println("Usage: warmly project create <name> [sourcePath]")
                return
            }
            val name = args[1]
            val sourcePath = if (args.size > 2) args[2] else null
            projectManager.createProject(name, sourcePath = sourcePath)
            println("Project '$name' created" + (if (sourcePath != null) " with source path: $sourcePath" else "."))
        }
        "list" -> {
            val projects = projectManager.listProjects()
            if (projects.isEmpty()) {
                println("No projects found.")
            } else {
                println("Projects:")
                projects.forEach { project ->
                    println("- ${project.name}" + (if (project.sourcePath != null) " (${project.sourcePath})" else ""))
                }
            }
        }
        "use" -> {
            if (args.size < 2) {
                println("Usage: warmly project use <name>")
                return
            }
            val name = args[1]
            val project = projectManager.getProject(name)
            if (project != null) {
                val config = configService.getConfig().copy(activeProjectId = name)
                configService.saveConfig(config)
                println("Now using project '$name'.")
            } else {
                println("Project '$name' not found.")
            }
        }
        "delete" -> {
            if (args.size < 2) {
                println("Usage: warmly project delete <name>")
                return
            }
            val name = args[1]
            projectManager.deleteProject(name)
            println("Project '$name' deleted.")
        }
        "config-runtime" -> {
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
            if (args.size < 2) {
                println("Project: ${project.name}")
                println("Runtime: ${project.runtimeType}")
                println("Target Models: ${if (project.targetModels.isEmpty()) "None" else project.targetModels.joinToString(", ")}")
                println("\nUsage: warmly project config-runtime <model1> [model2] ...")
                return
            }
            val models = args.drop(1)
            val updatedProject = project.copy(targetModels = models)
            projectManager.updateProject(updatedProject)
            println("Target models updated for project '$projectName'.")
        }
        "config-prediction" -> {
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
            if (args.size < 2) {
                println("Project: ${project.name}")
                println("Prediction Enabled: ${project.enablePrediction}")
                println("\nUsage: warmly project config-prediction <true|false>")
                return
            }
            val enabled = args[1].lowercase() == "true"
            val updatedProject = project.copy(enablePrediction = enabled)
            projectManager.updateProject(updatedProject)
            println("Prediction ${if (enabled) "ENABLED" else "DISABLED"} for project '$projectName'.")
        }
        "context" -> {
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

            val skills = skillLoader.listSkills(project)
            val prompts = promptManager.listPrompts(project)
            
            val context = ProjectContext(
                project = project,
                skills = skills,
                prompts = prompts
            )

            println("--- Project Context: ${project.name} ---")
            val json = Json { prettyPrint = true }
            println(json.encodeToString(context))
        }
        else -> println("Unknown project subcommand: $subCommand")
    }
}
