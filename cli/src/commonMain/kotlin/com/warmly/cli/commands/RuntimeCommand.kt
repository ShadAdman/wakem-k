package com.warmly.cli.commands

import com.warmly.config.ConfigServiceImpl
import com.warmly.runtime.OllamaRuntime
import kotlinx.coroutines.runBlocking

fun handleRuntimeCommands(args: List<String>) {
    if (args.isEmpty()) {
        println("Usage: warmly runtime [status|models|warmup|config-url]")
        return
    }

    val configService = ConfigServiceImpl()
    val config = configService.getConfig()
    val runtime = OllamaRuntime(config.ollamaUrl)

    when (val subCommand = args[0]) {
        "status" -> runBlocking {
            println("Checking Ollama status at ${config.ollamaUrl}...")
            if (runtime.checkHealth()) {
                println("Ollama is ONLINE and healthy.")
            } else {
                println("Ollama is OFFLINE or unreachable.")
            }
        }
        "models" -> runBlocking {
            println("Fetching models from Ollama...")
            val models = runtime.listModels()
            if (models.isEmpty()) {
                println("No models found or engine unreachable.")
            } else {
                println("Available Models:")
                models.forEach { println("- $it") }
            }
        }
        "warmup" -> {
            if (args.size < 2) {
                println("Usage: warmly runtime warmup <model-name> [keepAlive] [--no-wait]")
                return
            }
            val model = args[1]
            val keepAlive = if (args.size > 2 && !args[2].startsWith("--")) args[2] else "-1"
            val wait = !args.contains("--no-wait")

            runBlocking {
                val mode = if (wait) "standard" else "fire-and-forget"
                println("Triggering warmup for '$model' (mode: $mode, keepAlive: $keepAlive)...")
                if (runtime.warmup(model, keepAlive, wait)) {
                    println("Warmup request processed.")
                } else {
                    println("Failed to trigger warmup.")
                }
            }
        }
        "config-url" -> {
            if (args.size < 2) {
                println("Current Ollama URL: ${config.ollamaUrl}")
                println("Usage: warmly runtime config-url <url>")
                return
            }
            val newUrl = args[1]
            val updatedConfig = config.copy(ollamaUrl = newUrl)
            configService.saveConfig(updatedConfig)
            println("Ollama URL updated to: $newUrl")
        }
        else -> println("Unknown runtime subcommand: $subCommand")
    }
}
