package com.warmly.cli

import com.warmly.cli.commands.handleProjectCommands
import com.warmly.cli.commands.handlePromptCommands
import com.warmly.cli.commands.handlePredictCommand
import com.warmly.cli.commands.handleWarmCommand
import com.warmly.cli.commands.handleRuntimeCommands
import com.warmly.cli.commands.handleSkillCommands
import com.warmly.cli.commands.handleDaemonCommand
import com.warmly.cli.commands.handleConfigCommand
import com.warmly.cli.commands.printHelp
import com.warmly.core.BuildInfo

fun main(args: Array<String>) {
    if (args.isEmpty()) {
        runInteractiveMode()
    } else {
        handleArguments(args)
    }
}

private fun handleArguments(args: Array<String>) {
    when (val command = args[0]) {
        "project" -> handleProjectCommands(args.drop(1))
        "skill" -> handleSkillCommands(args.drop(1))
        "prompt" -> handlePromptCommands(args.drop(1))
        "predict" -> handlePredictCommand(args.drop(1))
        "warm" -> handleWarmCommand(args.drop(1))
        "daemon" -> handleDaemonCommand(args.drop(1))
        "runtime" -> handleRuntimeCommands(args.drop(1))
        "config" -> handleConfigCommand(args.drop(1))
        "--version", "-v" -> {
            println("${BuildInfo.APP_NAME} version ${BuildInfo.VERSION}")
        }
        "--help", "-h" -> {
            printHelp()
        }
        else -> {
            println("Unknown command: $command")
            printHelp()
        }
    }
}
