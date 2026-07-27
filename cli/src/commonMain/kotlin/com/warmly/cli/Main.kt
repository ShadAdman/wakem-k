package com.warmly.cli

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.runMosaic
import com.jakewharton.mosaic.ui.Column
import com.warmly.core.BuildInfo
import com.warmly.terminal.Header
import com.warmly.terminal.StatusLine
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking

fun main(args: Array<String>) {
    if (args.isEmpty()) {
        runInteractiveMode()
    } else {
        handleArguments(args)
    }
}

private fun handleArguments(args: Array<String>) {
    when (val command = args[0]) {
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

private fun printHelp() {
    println("""
        ${BuildInfo.APP_NAME} - Predictive AI Warmup CLI

        Usage: warmly [command] [options]

        Commands:
          (none)         Launch interactive mode

        Options:
          -v, --version  Show version information
          -h, --help     Show this help message
    """.trimIndent())
}

private fun runInteractiveMode() = runBlocking {
    runMosaic {
        var status by remember { mutableStateOf("Initializing warmup engine...") }

        Column {
            Header("${BuildInfo.APP_NAME} CLI")
            StatusLine(status)
        }

        LaunchedEffect(Unit) {
            delay(2000)
            status = "Ready."
        }
    }
}
