package com.warmly.platform

interface Platform {
    val name: String
    val version: String
    val warmlyDir: String
    fun executeCommand(command: String): String?
}

expect fun getPlatform(): Platform
