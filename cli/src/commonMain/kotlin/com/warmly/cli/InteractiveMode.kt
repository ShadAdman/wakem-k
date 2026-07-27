package com.warmly.cli

import androidx.compose.runtime.*
import com.jakewharton.mosaic.layout.onKeyEvent
import com.jakewharton.mosaic.modifier.Modifier
import com.jakewharton.mosaic.runMosaic
import com.jakewharton.mosaic.ui.*
import com.warmly.config.ConfigServiceImpl
import com.warmly.core.*
import com.warmly.prediction.DefaultPredictionEngine
import com.warmly.project.ProjectManagerImpl
import com.warmly.prompts.PromptManagerImpl
import com.warmly.runtime.OllamaRuntime
import com.warmly.skills.SkillLoaderImpl
import com.warmly.terminal.*
import kotlinx.coroutines.runBlocking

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

        val config = configService.getConfig()
        val project = config.activeProjectId?.let { projectManager.getProject(it) }
        val runtime = OllamaRuntime(config.ollamaUrl)

        LaunchedEffect(project) {
            if (project != null) {
                status = "Checking runtime..."
                isHealthy = runtime.checkHealth()
                
                status = "Loading context..."
                val skills = skillLoader.listSkills(project)
                val prompts = promptManager.listPrompts(project)
                skillCount = skills.size
                promptCount = prompts.size
                
                status = "Running prediction..."
                predictions = predictionEngine.predictModels(ProjectContext(project, skills, prompts))
                
                status = "Ready."
            } else {
                status = "No active project. Use 'warmly project use <name>'."
            }
        }

        Box(
            modifier = Modifier.onKeyEvent { event ->
                if (event.key == "q" || event.key == "Q") {
                    println("Quitting...")
                    // Current Mosaic 0.18.0 doesn't have an easy "quit" from within Composable
                    // but we can signal termination here.
                }
                true
            }
        ) {
            Column {
                Header(BuildInfo.APP_NAME, BuildInfo.VERSION)
                Text("") // Spacer

                if (project != null) {
                    InfoRow("Project", project.name)
                    InfoRow(
                        label = "Runtime", 
                        value = "${project.runtimeType} ● ${if (isHealthy) "Connected" else "Disconnected"}",
                        color = if (isHealthy) Color.Green else Color.Red
                    )
                    
                    if (project.targetModels.isNotEmpty()) {
                        InfoRow("Target Models", project.targetModels.joinToString(", "))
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
                    Text("Please run: warmly project use <name>", color = Color(128, 128, 128))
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
    }
}
