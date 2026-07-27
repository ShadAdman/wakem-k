package com.warmly.cli.commands

import com.warmly.config.ConfigServiceImpl

fun handleConfigCommand(args: List<String>) {
    val configService = ConfigServiceImpl()
    val config = configService.getConfig()

    if (args.isEmpty()) {
        println("Warmly Global Configuration:")
        println("- Active Project: ${config.activeProjectId ?: "None"}")
        println("- Ollama URL: ${config.ollamaUrl}")
        println("- Daemon Interval: ${config.daemonIntervalMinutes} minutes")
        println("- Warmup Cooldown: ${config.warmupCooldownMinutes} minutes")
        println("\nUsage: warmly config <key> <value>")
        println("Keys: daemon-interval, warmup-cooldown")
        return
    }

    if (args.size < 2) {
        println("Usage: warmly config <key> <value>")
        return
    }

    val key = args[0]
    val value = args[1]

    val updatedConfig = when (key) {
        "daemon-interval" -> config.copy(daemonIntervalMinutes = value.toIntOrNull() ?: config.daemonIntervalMinutes)
        "warmup-cooldown" -> config.copy(warmupCooldownMinutes = value.toIntOrNull() ?: config.warmupCooldownMinutes)
        else -> {
            println("Unknown config key: $key")
            return
        }
    }

    configService.saveConfig(updatedConfig)
    println("Config updated: $key = $value")
}
