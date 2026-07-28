package com.wakem.platform

interface Platform {
    val name: String
    val version: String
    val wakemDir: String
    fun executeCommand(command: String): String?
    fun getCurrentTimeMillis(): Long
}

expect fun getPlatform(): Platform
