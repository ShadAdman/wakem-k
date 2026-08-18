package com.wakem.cli

import com.wakem.cli.commands.handleResourcesCommand
import com.wakem.cli.commands.handleProjectCommands
import com.wakem.cli.commands.handlePromptCommands
import com.wakem.cli.commands.handlePredictCommand
import com.wakem.cli.commands.handleWarmCommand
import com.wakem.cli.commands.handleRuntimeCommands
import com.wakem.cli.commands.handleSkillCommands
import com.wakem.cli.commands.handleDaemonCommand
import com.wakem.cli.commands.handleConfigCommand
import com.wakem.cli.commands.printHelp
import com.wakem.core.BuildInfo

fun main(args: Array<String>) {
    if (args.isEmpty()) {
        runInteractiveMode()
    } else {
        handleArguments(args)
    }
}

private fun handleArguments(args: Array<String>) {
    when (val command = args[0]) {
        "resources" -> handleResourcesCommand()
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
