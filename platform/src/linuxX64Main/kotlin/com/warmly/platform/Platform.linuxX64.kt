package com.warmly.platform

actual fun getPlatform(): Platform = object : Platform {
    override val name: String = "Linux x64"
    override val version: String = "N/A"
}
