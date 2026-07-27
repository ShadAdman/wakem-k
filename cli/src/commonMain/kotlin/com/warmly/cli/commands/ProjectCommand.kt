package com.warmly.cli.commands

import com.warmly.config.ConfigServiceImpl
import com.warmly.project.ProjectManagerImpl

fun handleProjectCommands(args: List<String>) {
    if (args.isEmpty()) {
        println("Usage: warmly project [create|list|use|delete]")
        return
    }

    val projectManager = ProjectManagerImpl()
    val configService = ConfigServiceImpl()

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
        else -> println("Unknown project subcommand: $subCommand")
    }
}
