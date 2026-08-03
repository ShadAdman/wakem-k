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

fun runInteractiveMode() = runBlocking {
    val configService = ConfigServiceImpl()
    val projectManager = ProjectManagerImpl()
    val skillLoader = SkillLoaderImpl()
    val promptManager = PromptManagerImpl()
    val predictionEngine = DefaultPredictionEngine()

    runMosaic {
        var status by remember { mutableStateOf("Ready.") }
        var isHealthy by remember { mutableStateOf(false) }
        var predictions by remember { mutableStateOf<List<ModelPrediction>>(emptyList()) }
        var skillCount by remember { mutableIntStateOf(0) }
        var promptCount by remember { mutableIntStateOf(0) }
        var project by remember { mutableStateOf<Project?>(null) }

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
                        this@runBlocking.cancel()
                    }
                    "w", "W" -> {
                        if (project != null) {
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
                        status = "Refreshing prompts..."
                    }
                    "s", "S" -> {
                        status = "Refreshing skills..."
                    }
                }
                true
            }
        ) {
            Column {
                Header(BuildInfo.APP_NAME, BuildInfo.VERSION)
                Text("") // Spacer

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

                Text("") // Spacer
                StatusLine(status, if (status == "Ready.") Color.Green else Color.Unspecified)
                
                Text("") // Spacer
                MenuHint(listOf(
                    "W" to "Warm model",
                    "P" to "Prompts",
                    "S" to "Skills",
                    "Q" to "Quit"
                ))
            }
        }
        
        LaunchedEffect(Unit) {
            // Keep the UI alive by suspending until cancelled
            awaitCancellation()
        }
    }
}
