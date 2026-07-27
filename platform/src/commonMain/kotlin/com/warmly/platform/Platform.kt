package com.warmly.platform

interface Platform {
    val name: String
    val version: String
}

expect fun getPlatform(): Platform
