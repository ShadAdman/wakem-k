package com.warmly.cli.commands

import com.warmly.config.ConfigServiceImpl
import com.warmly.core.ProjectContext
import com.warmly.core.WarmupPlan
import com.warmly.platform.getPlatform
import com.warmly.prediction.DefaultPredictionEngine
import com.warmly.project.ProjectManagerImpl
import com.warmly.prompts.PromptManagerImpl
import com.warmly.runtime.OllamaRuntime
import com.warmly.skills.SkillLoaderImpl
import com.warmly.warmup.WarmupEvent
import com.warmly.warmup.WarmupOrchestratorImpl
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.runBlocking
import kotlin.time.Duration.Companion.minutes

fun handleDaemonCommand(args: List<String>) {
    println("Starting Warmly Daemon...")
    println("Use Ctrl+C to stop.")

    val platform = getPlatform()
    val configService = ConfigServiceImpl()
    val projectManager = ProjectManagerImpl()
    val skillLoader = SkillLoaderImpl()
    val promptManager = PromptManagerImpl()
    val predictionEngine = DefaultPredictionEngine()

    runBlocking {
        while (true) {
            val config = configService.getConfig()
            val projectName = config.activeProjectId
            
            if (projectName != null) {
                val project = projectManager.getProject(projectName)
                if (project != null) {
                    val currentTime = platform.getCurrentTimeMillis()
                    val cooldownMillis = config.warmupCooldownMinutes.toLong() * 60 * 1000
                    
                    val timeSinceLastWarmup = currentTime - project.lastWarmupTimestamp
                    
                    if (timeSinceLastWarmup >= cooldownMillis) {
                        println("[${platform.getCurrentTimeMillis()}] Triggering scheduled warmup for '${project.name}'...")
                        
                        val runtime = OllamaRuntime(config.ollamaUrl)
                        val orchestrator = WarmupOrchestratorImpl(runtime)

                        val skills = skillLoader.listSkills(project)
                        val prompts = promptManager.listPrompts(project)
                        val context = ProjectContext(project, skills, prompts)

                        val predictions = predictionEngine.predictModels(context)
                        val modelsToWarm = predictions.map { it.modelName }

                        if (modelsToWarm.isNotEmpty()) {
                            val plan = WarmupPlan(
                                id = "daemon_${project.id}",
                                projectId = project.id,
                                modelsToLoad = modelsToWarm,
                                primingPrompts = prompts.map { it.text }
                            )

                            orchestrator.execute(plan).collect { event ->
                                when (event) {
                                    is WarmupEvent.ModelLoaded -> println("  [OK] Model '${event.model}' loaded.")
                                    is WarmupEvent.Error -> println("  [ERROR] ${event.message}")
                                    else -> {}
                                }
                            }
                            
                            // Update last warmup time
                            projectManager.updateProject(project.copy(lastWarmupTimestamp = currentTime))
                        }
                    } else {
                        val minutesLeft = ((cooldownMillis - timeSinceLastWarmup) / (60 * 1000)).toInt()
                        // println("Next warmup for '${project.name}' in $minutesLeft minutes.")
                    }
                }
            } else {
                println("No active project. Daemon waiting...")
            }

            delay(config.daemonIntervalMinutes.minutes)
        }
    }
}
