package com.wakem.cli.commands

import com.wakem.core.BuildInfo

fun printHelp() {
    println("""
        ${BuildInfo.APP_NAME} - Predictive AI Warmup CLI

        Usage: wakem [command] [options]

        Commands:
          resources      Show current system resource usage and limits
          project        Manage projects (CRUD, config-runtime, context)
          skill          Manage project skills (Markdown files)
          prompt         Manage project prompts (JSONL storage)
          runtime        Manage local AI runtime (Ollama)
          predict        Predict models to warm up based on context
          warm           Execute warmup plan (supports --force, --allow-high-memory)
          daemon         Run Wakem in background for automatic warmup
          config         Manage global settings (cooldown, daemon, resource limits)
          (none)         Launch interactive mode

        Options:
          -v, --version  Show version information
          -h, --help     Show this help message
    """.trimIndent())
}
