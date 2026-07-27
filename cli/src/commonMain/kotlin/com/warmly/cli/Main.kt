package com.warmly.cli

import com.jakewharton.mosaic.runMosaic
import com.warmly.terminal.Header
import com.warmly.terminal.StatusLine
import kotlinx.coroutines.delay

import kotlinx.coroutines.runBlocking

fun main() = runBlocking {
    runMosaic {
        setContent {
            Header("Warmly CLI")
            StatusLine("Initializing warmup engine...")
        }
        
        // Simulate initialization
        delay(2000)
        
        setContent {
            Header("Warmly CLI")
            StatusLine("Ready.")
        }
    }
}
