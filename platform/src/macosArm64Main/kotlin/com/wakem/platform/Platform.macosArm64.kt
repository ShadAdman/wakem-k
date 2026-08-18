package com.wakem.platform

import kotlinx.cinterop.*
import platform.posix.*

@OptIn(ExperimentalForeignApi::class)
actual fun getPlatform(): Platform = object : Platform {
    override val name: String = "macOS Arm64"
    override val version: String = "N/A"
    override val wakemDir: String by lazy {
        val home = getenv("HOME")?.toKString() ?: ""
        "$home/.wakem"
    }

    override fun executeCommand(command: String): String? {
        val fp = popen(command, "r") ?: return null
        val buffer = ByteArray(1024)
        val result = StringBuilder()
        
        try {
            while (true) {
                val line = fgets(buffer.refTo(0), buffer.size, fp) ?: break
                result.append(line.toKString())
            }
        } finally {
            pclose(fp)
        }
        return result.toString()
    }

    override fun getCurrentTimeMillis(): Long {
        return time(null) * 1000L
    }

    override val resourceChecker: SystemResourceChecker = DummyResourceChecker()
}
