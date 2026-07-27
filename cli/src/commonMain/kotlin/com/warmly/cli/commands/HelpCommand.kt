package com.warmly.cli.commands

import com.warmly.core.BuildInfo

fun printHelp() {
    println("""
        ${BuildInfo.APP_NAME} - Predictive AI Warmup CLI

        Usage: warmly [command] [options]

        Commands:
          project        Manage warmup projects (CRUD, config-runtime)
          skill          Manage project skills (Markdown files)
          prompt         Manage project prompts (JSONL storage)
          runtime        Manage local AI runtime (Ollama)
          (none)         Launch interactive mode

        Options:
          -v, --version  Show version information
          -h, --help     Show this help message
    """.trimIndent())
}
