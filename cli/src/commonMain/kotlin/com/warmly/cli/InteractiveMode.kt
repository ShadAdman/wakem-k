package com.warmly.cli

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jakewharton.mosaic.runMosaic
import com.jakewharton.mosaic.ui.Column
import com.jakewharton.mosaic.ui.Text
import com.warmly.config.ConfigServiceImpl
import com.warmly.core.BuildInfo
import com.warmly.terminal.Header
import com.warmly.terminal.StatusLine
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking

fun runInteractiveMode() = runBlocking {
    val configService = ConfigServiceImpl()
    val config = configService.getConfig()

    runMosaic {
        var status by remember { mutableStateOf("Initializing warmup engine...") }

        Column {
            Header("${BuildInfo.APP_NAME} CLI")
            Text("Active Project: ${config.activeProjectId ?: "None"}")
            StatusLine(status)
        }

        LaunchedEffect(Unit) {
            delay(2000)
            status = "Ready."
        }
    }
}
