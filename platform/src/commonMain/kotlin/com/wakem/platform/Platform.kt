package com.wakem.platform

interface Platform {
    val name: String
    val version: String
    val wakemDir: String
    fun executeCommand(command: String): String?
    fun getCurrentTimeMillis(): Long
    val resourceChecker: SystemResourceChecker
}

expect fun getPlatform(): Platform
