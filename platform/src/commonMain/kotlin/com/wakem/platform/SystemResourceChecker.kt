package com.wakem.platform

data class SystemResources(
    val cpuLoadPercent: Double,
    val availableMemoryMb: Long,
    val totalMemoryMb: Long,
    val gpuAvailable: Boolean = false,
    val vramAvailableMb: Long = 0
)

interface SystemResourceChecker {
    fun checkResources(): SystemResources
}
