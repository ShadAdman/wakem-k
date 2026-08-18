package com.wakem.platform

import kotlinx.cinterop.*
import platform.posix.*

@OptIn(ExperimentalForeignApi::class)
class LinuxResourceChecker : SystemResourceChecker {
    override fun checkResources(): SystemResources {
        val memInfo = readProcFile("/proc/meminfo")
        val totalMem = parseMem(memInfo, "MemTotal")
        val availMem = parseMem(memInfo, "MemAvailable")

        val loadAvg = readProcFile("/proc/loadavg")
        val cpuLoad = parseLoadAvg(loadAvg)

        // sysconf(_SC_NPROCESSORS_ONLN) is often 84 or similar constant
        // In KMP platform.posix, it might be available as _SC_NPROCESSORS_ONLN
        // If not, we'll assume 1 or try to read from /proc/cpuinfo
        val numCores = sysconf(84).toDouble() // 84 is _SC_NPROCESSORS_ONLN on many linux systems
        val cpuLoadPercent = if (numCores > 0) (cpuLoad / numCores) * 100.0 else cpuLoad * 100.0

        return SystemResources(
            cpuLoadPercent = cpuLoadPercent,
            availableMemoryMb = availMem / 1024,
            totalMemoryMb = totalMem / 1024,
            gpuAvailable = false // Placeholder for now
        )
    }

    private fun readProcFile(path: String): String {
        val file = fopen(path, "r") ?: return ""
        val buffer = ByteArray(4096)
        val result = StringBuilder()
        try {
            while (true) {
                val line = fgets(buffer.refTo(0), buffer.size, file) ?: break
                result.append(line.toKString())
            }
        } finally {
            fclose(file)
        }
        return result.toString()
    }

    private fun parseMem(content: String, key: String): Long {
        val line = content.lines().find { it.startsWith(key) } ?: return 0
        return line.split(Regex("\\s+")).getOrNull(1)?.toLongOrNull() ?: 0
    }

    private fun parseLoadAvg(content: String): Double {
        return content.split(" ").firstOrNull()?.toDoubleOrNull() ?: 0.0
    }
}
