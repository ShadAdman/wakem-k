package com.warmly.platform

actual fun getPlatform(): Platform = object : Platform {
    override val name: String = "Windows x64"
    override val version: String = "N/A"
}
