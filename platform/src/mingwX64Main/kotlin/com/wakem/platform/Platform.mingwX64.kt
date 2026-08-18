package com.wakem.platform

import kotlinx.cinterop.*
import platform.posix.*

@OptIn(ExperimentalForeignApi::class)
actual fun getPlatform(): Platform = object : Platform {
    override val name: String = "Windows x64"
    override val version: String = "N/A"
    override val wakemDir: String by lazy {
        val home = getenv("USERPROFILE")?.toKString() ?: ""
        "$home\\.wakem"
    }

    override fun executeCommand(command: String): String? {
        // Use _popen and _pclose on Windows
        val fp = _popen(command, "r") ?: return null
        val buffer = ByteArray(1024)
        val result = StringBuilder()
        
        try {
            while (true) {
                val line = fgets(buffer.refTo(0), buffer.size, fp) ?: break
                result.append(line.toKString())
            }
        } finally {
            _pclose(fp)
        }
        return result.toString()
    }

    override fun getCurrentTimeMillis(): Long {
        return time(null) * 1000L
    }

    override val resourceChecker: SystemResourceChecker = DummyResourceChecker()
}
