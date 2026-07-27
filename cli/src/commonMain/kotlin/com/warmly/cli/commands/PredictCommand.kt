package com.warmly.cli.commands

import com.warmly.config.ConfigServiceImpl
import com.warmly.core.ProjectContext
import com.warmly.prediction.DefaultPredictionEngine
import com.warmly.project.ProjectManagerImpl
import com.warmly.prompts.PromptManagerImpl
import com.warmly.skills.SkillLoaderImpl

fun handlePredictCommand(args: List<String>) {
    val configService = ConfigServiceImpl()
    val projectManager = ProjectManagerImpl()
    val skillLoader = SkillLoaderImpl()
    val promptManager = PromptManagerImpl()
    val predictionEngine = DefaultPredictionEngine()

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

    println("Running prediction for project '${project.name}'...")
    if (!project.enablePrediction) {
        println("(Prediction engine is currently DISABLED for this project. Using target models.)")
    }

    val predictions = predictionEngine.predictModels(context)

    if (predictions.isEmpty()) {
        println("No models predicted for this project.")
    } else {
        println("Predicted models:")
        predictions.forEach { 
            println("- ${it.modelName} (Confidence: ${(it.confidence * 100).toInt()}%)")
            println("  Rationale: ${it.rationale}")
        }
    }
}
