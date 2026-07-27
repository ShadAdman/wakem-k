package com.warmly.cli.commands

import com.warmly.config.ConfigServiceImpl
import com.warmly.core.ProjectContext
import com.warmly.core.WarmupPlan
import com.warmly.prediction.DefaultPredictionEngine
import com.warmly.project.ProjectManagerImpl
import com.warmly.prompts.PromptManagerImpl
import com.warmly.runtime.OllamaRuntime
import com.warmly.skills.SkillLoaderImpl
import com.warmly.warmup.WarmupEvent
import com.warmly.warmup.WarmupOrchestratorImpl
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking

fun handleWarmCommand(args: List<String>) {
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

    val runtime = OllamaRuntime(config.ollamaUrl)
    val orchestrator = WarmupOrchestratorImpl(runtime)

    // 1. Build Context
    val skills = skillLoader.listSkills(project)
    val prompts = promptManager.listPrompts(project)
    val context = ProjectContext(project, skills, prompts)

    // 2. Predict Models
    val predictions = predictionEngine.predictModels(context)
    val modelsToWarm = predictions.map { it.modelName }

    if (modelsToWarm.isEmpty()) {
        println("No models identified for warmup.")
        return
    }

    // 3. Prepare Priming Prompts
    // In a real scenario, we might generate these based on skills.
    // For now, use manual prompts as priming prompts.
    val primingPrompts = prompts.map { it.text }

    val plan = WarmupPlan(
        id = "plan_${project.id}",
        projectId = project.id,
        modelsToLoad = modelsToWarm,
        primingPrompts = primingPrompts
    )

    // 4. Execute Plan
    println("Starting warmup for project '${project.name}'...")
    runBlocking {
        orchestrator.execute(plan).collect { event ->
            when (event) {
                is WarmupEvent.ModelLoading -> println("-> Loading model: ${event.model}...")
                is WarmupEvent.ModelLoaded -> println("   [OK] Model '${event.model}' is in memory.")
                is WarmupEvent.PrimingPrompt -> println("-> Priming with: \"${event.prompt.take(40)}...\"")
                is WarmupEvent.PromptCompleted -> println("   [OK] Priming successful.")
                is WarmupEvent.Error -> println("   [ERROR] ${event.message}")
                WarmupEvent.Completed -> println("\nWarmup COMPLETED for project '${project.name}'.")
            }
        }
    }
}
