package com.warmly.platform

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import platform.posix.getenv

@OptIn(ExperimentalForeignApi::class)
actual fun getPlatform(): Platform = object : Platform {
    override val name: String = "macOS Arm64"
    override val version: String = "N/A"
    override val warmlyDir: String by lazy {
        val home = getenv("HOME")?.toKString() ?: ""
        "$home/.warmly"
    }
}
