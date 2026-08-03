package com.wakem.cli

import androidx.compose.runtime.*
import com.jakewharton.mosaic.layout.onKeyEvent
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.runMosaic
import com.jakewharton.mosaic.ui.*
import com.wakem.config.ConfigServiceImpl
import com.wakem.core.*
import com.wakem.prediction.DefaultPredictionEngine
import com.wakem.project.ProjectManagerImpl
import com.wakem.prompts.PromptManagerImpl
import com.wakem.runtime.OllamaRuntime
import com.wakem.skills.SkillLoaderImpl
import com.wakem.terminal.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collect

enum class InteractiveView {
    Dashboard,
    Prompts,
    Skills
}

fun runInteractiveMode() = runBlocking {
    val configService = ConfigServiceImpl()
    val projectManager = ProjectManagerImpl()
    val skillLoader = SkillLoaderImpl()
    val promptManager = PromptManagerImpl()
    val predictionEngine = DefaultPredictionEngine()
    val quit = CompletableDeferred<Unit>()

    runMosaic {
        var status by remember { mutableStateOf("Ready.") }
        var isHealthy by remember { mutableStateOf(false) }
        var predictions by remember { mutableStateOf<List<ModelPrediction>>(emptyList()) }
        var skillCount by remember { mutableIntStateOf(0) }
        var promptCount by remember { mutableIntStateOf(0) }
        var project by remember { mutableStateOf<Project?>(null) }
        var currentView by remember { mutableStateOf(InteractiveView.Dashboard) }
        var promptsList by remember { mutableStateOf<List<Prompt>>(emptyList()) }
        var skillsList by remember { mutableStateOf<List<Skill>>(emptyList()) }

        LaunchedEffect(Unit) {
            val config = configService.getConfig()
            project = config.activeProjectId?.let { projectManager.getProject(it) }
            val runtime = OllamaRuntime(config.ollamaUrl)
            
            if (project != null) {
                status = "Checking runtime..."
                isHealthy = runtime.checkHealth()
                
                var errorMsg: String? = null
                if (isHealthy) {
                    val installedModels = runtime.listModels()
                    val missingModels = project!!.targetModels.filter { target ->
                        val targetLower = target.lowercase()
                        !installedModels.any { installed ->
                            val installedLower = installed.lowercase()
                            installedLower == targetLower || installedLower == "$targetLower:latest"
                        }
                    }
                    if (missingModels.isNotEmpty()) {
                        errorMsg = "Error: Models not installed: ${missingModels.joinToString(", ")}"
                    }
                }

                status = "Loading context..."
                val skills = skillLoader.listSkills(project!!)
                val prompts = promptManager.listPrompts(project!!)
                skillsList = skills
                promptsList = prompts
                skillCount = skills.size
                promptCount = prompts.size
                
                status = "Running prediction..."
                predictions = predictionEngine.predictModels(ProjectContext(project!!, skills, prompts))
                
                status = errorMsg ?: "Ready."
            } else {
                status = "No active project. Use 'wakem project use <name>'."
            }
        }

        Box(
            modifier = Modifier.onKeyEvent { event ->
                when (event.key) {
                    "q", "Q" -> {
                        quit.complete(Unit)
                    }
                    "Escape" -> {
                        currentView = InteractiveView.Dashboard
                        status = "Ready."
                    }
                    "w", "W" -> {
                        if (currentView == InteractiveView.Dashboard && project != null) {
                            val scope = CoroutineScope(Dispatchers.Default)
                            scope.launch {
                                status = "Checking models..."
                                val runtime = OllamaRuntime(configService.getConfig().ollamaUrl)
                                val installedModels = runtime.listModels()
                                val missingModels = project!!.targetModels.filter { target ->
                                    val targetLower = target.lowercase()
                                    !installedModels.any { installed ->
                                        val installedLower = installed.lowercase()
                                        installedLower == targetLower || installedLower == "$targetLower:latest"
                                    }
                                }
                                
                                if (missingModels.isNotEmpty()) {
                                    status = "Error: Models not installed: ${missingModels.joinToString(", ")}"
                                } else {
                                    status = "Warm started."
                                }
                            }
                        }
                    }
                    "p", "P" -> {
                        if (currentView == InteractiveView.Dashboard && project != null) {
                            currentView = InteractiveView.Prompts
                            status = "Viewing prompts. ESC to back."
                        }
                    }
                    "s", "S" -> {
                        if (currentView == InteractiveView.Dashboard && project != null) {
                            currentView = InteractiveView.Skills
                            status = "Viewing skills. ESC to back."
                        }
                    }
                }
                true
            }
        ) {
            Column {
                Header(BuildInfo.APP_NAME, BuildInfo.VERSION)
                Text("") // Spacer

                when (currentView) {
                    InteractiveView.Dashboard -> {
                        if (project != null) {
                            InfoRow("Project", project!!.name)
                            InfoRow(
                                label = "Runtime", 
                                value = "${project!!.runtimeType} ● ${if (isHealthy) "Connected" else "Disconnected"}",
                                color = if (isHealthy) Color.Green else Color.Red
                            )
                            
                            if (project!!.targetModels.isNotEmpty()) {
                                InfoRow("Target Models", project!!.targetModels.joinToString(", "))
                            }
                            
                            Text("") // Spacer
                            Text("Prediction", textStyle = TextStyle.Bold)
                            if (predictions.isEmpty()) {
                                Text("  No models predicted.")
                            } else {
                                predictions.forEach { 
                                    Text("  ● ${it.modelName} (${(it.confidence * 100).toInt()}%)", color = Color.Cyan)
                                    Text("    Rationale: ${it.rationale}", color = Color(128, 128, 128))
                                }
                            }

                            Text("") // Spacer
                            Row {
                                InfoRow("Recent prompts", promptCount.toString())
                                Text("   ")
                                InfoRow("Skills loaded", skillCount.toString())
                            }
                        } else {
                            Text("No active project selected.", color = Color.Yellow)
                            Text("Please run: wakem project use <name>", color = Color(128, 128, 128))
                        }
                    }
                    InteractiveView.Prompts -> {
                        Text("Prompts", textStyle = TextStyle.Bold)
                        if (promptsList.isEmpty()) {
                            Text("  No prompts found.")
                        } else {
                            promptsList.forEach { 
                                Text("  [${it.id}] ${it.text}")
                            }
                        }
                    }
                    InteractiveView.Skills -> {
                        Text("Skills", textStyle = TextStyle.Bold)
                        if (skillsList.isEmpty()) {
                            Text("  No skills found.")
                        } else {
                            skillsList.forEach { 
                                Text("  - ${it.name}")
                            }
                        }
                    }
                }

                Text("") // Spacer
                StatusLine(status, if (status == "Ready.") Color.Green else Color.Unspecified)
                
                Text("") // Spacer
                val hints = mutableListOf("Q" to "Quit")
                if (currentView != InteractiveView.Dashboard) {
                    hints.add("ESC" to "Back")
                } else {
                    hints.add("W" to "Warm model")
                    hints.add("P" to "Prompts")
                    hints.add("S" to "Skills")
                }
                MenuHint(hints)
            }
        }
        
        LaunchedEffect(Unit) {
            quit.await()
        }
    }
}
