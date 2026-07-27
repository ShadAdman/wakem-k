package com.warmly.cli.commands

import com.warmly.config.ConfigServiceImpl
import com.warmly.project.ProjectManagerImpl
import com.warmly.skills.SkillLoaderImpl

fun handleSkillCommands(args: List<String>) {
    if (args.isEmpty()) {
        println("Usage: warmly skill [path|list|show]")
        return
    }

    val configService = ConfigServiceImpl()
    val projectManager = ProjectManagerImpl()
    val skillLoader = SkillLoaderImpl()

    val config = configService.getConfig()
    val projectName = config.activeProjectId
    if (projectName == null) {
        println("Error: No active project selected. Use 'warmly project use <name>'.")
        return
    }

    val project = projectManager.getProject(projectName)
    if (project == null) {
        println("Error: Active project '$projectName' not found.")
        return
    }

    when (val subCommand = args[0]) {
        "path" -> {
            if (args.size < 2) {
                println("Current explicit skill path: ${project.skillPath ?: "Not set"}")
                println("Project source path: ${project.sourcePath ?: "Not set"}")
                if (project.sourcePath != null) {
                    println("Internal skills checked at: ${project.sourcePath}/.warmly/skills")
                }
                println("\nTo set explicit path: warmly skill path <absolute-path>")
                return
            }
            val newPath = args[1]
            val updatedProject = project.copy(skillPath = newPath)
            projectManager.updateProject(updatedProject)
            println("Skill path updated for project '$projectName'.")
        }
        "list" -> {
            val skills = skillLoader.listSkills(project)
            if (skills.isEmpty()) {
                println("No skills found for project '$projectName'.")
                println("Paths checked:")
                project.skillPath?.let { println("- Explicit: $it") }
                project.sourcePath?.let { println("- Internal: $it/.warmly/skills") }
            } else {
                println("Skills available for '$projectName':")
                skills.forEach { println("- ${it.name}") }
            }
        }
        "show" -> {
            if (args.size < 2) {
                println("Usage: warmly skill show <skill-name>")
                return
            }
            val skillName = args[1]
            val skill = skillLoader.loadSkill(project, skillName)
            if (skill != null) {
                println("--- Skill: ${skill.name} ---")
                println(skill.content)
            } else {
                println("Error: Skill '$skillName' not found in project paths.")
            }
        }
        else -> println("Unknown skill subcommand: $subCommand")
    }
}
