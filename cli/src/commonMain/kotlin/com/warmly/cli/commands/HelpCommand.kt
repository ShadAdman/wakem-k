package com.warmly.cli.commands

import com.warmly.core.BuildInfo

fun printHelp() {
    println("""
        ${BuildInfo.APP_NAME} - Predictive AI Warmup CLI

        Usage: warmly [command] [options]

        Commands:
          project        Manage projects (CRUD, config-runtime, context)
          skill          Manage project skills (Markdown files)
          prompt         Manage project prompts (JSONL storage)
          runtime        Manage local AI runtime (Ollama)
          predict        Predict models to warm up based on context
          warm           Execute warmup plan for active project
          (none)         Launch interactive mode

        Options:
          -v, --version  Show version information
          -h, --help     Show this help message
    """.trimIndent())
}
