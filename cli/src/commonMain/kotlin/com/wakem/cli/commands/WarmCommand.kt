package com.wakem.cli.commands

import com.wakem.config.ConfigServiceImpl
import com.wakem.core.ProjectContext
import com.wakem.core.WarmupPlan
import com.wakem.prediction.DefaultPredictionEngine
import com.wakem.project.ProjectManagerImpl
import com.wakem.prompts.PromptManagerImpl
import com.wakem.runtime.OllamaRuntime
import com.wakem.skills.SkillLoaderImpl
import com.wakem.warmup.WarmupEvent
import com.wakem.warmup.WarmupOrchestratorImpl
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking

fun handleWarmCommand(args: List<String>) {
    val force = args.contains("--force")
    val allowHighMemory = args.contains("--allow-high-memory")
    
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

    // Check if models are installed
    val missingModels = runBlocking {
        val installedModels = runtime.listModels()
        project.targetModels.filter { target ->
            val targetLower = target.lowercase()
            !installedModels.any { installed ->
                val installedLower = installed.lowercase()
                installedLower == targetLower || installedLower == "$targetLower:latest"
            }
        }
    }
    
    if (missingModels.isNotEmpty()) {
        println("Error: The following configured models are not installed in this system: ${missingModels.joinToString(", ")}")
        return
    }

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

    // Merge resource limits: project limits override global limits if present
    var limits = project.resourceLimits ?: config.resourceLimits
    if (allowHighMemory) {
        limits = limits.copy(minAvailableMemoryMb = 0)
    }

    // 4. Execute Plan
    println("Starting warmup for project '${project.name}'...")
    runBlocking {
        orchestrator.execute(plan, limits, force).collect { event ->
            when (event) {
                is WarmupEvent.ModelLoading -> println("-> Loading model: ${event.model}...")
                is WarmupEvent.ModelLoaded -> println("   [OK] Model '${event.model}' is in memory.")
                is WarmupEvent.PrimingPrompt -> println("-> Priming with: \"${event.prompt.take(40)}...\"")
                is WarmupEvent.PromptCompleted -> println("   [OK] Priming successful.")
                is WarmupEvent.Error -> println("   [ERROR] ${event.message}")
                is WarmupEvent.Deferred -> {
                    println("\n   [WARNING] Warmup DEFERRED: ${event.reason}")
                    println("   Use --force to override or adjust limits in config.")
                }
                WarmupEvent.Completed -> println("\nWarmup COMPLETED for project '${project.name}'.")
            }
        }
    }
}
