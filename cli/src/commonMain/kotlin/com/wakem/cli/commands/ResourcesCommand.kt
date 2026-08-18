package com.wakem.cli.commands

import com.wakem.config.ConfigServiceImpl
import com.wakem.platform.getPlatform

fun handleResourcesCommand() {
    val platform = getPlatform()
    val configService = ConfigServiceImpl()
    val config = configService.getConfig()

    val resources = platform.resourceChecker.checkResources()
    
    val cpuExceeded = resources.cpuLoadPercent > config.resourceLimits.maxCpuLoadPercent
    val memExceeded = resources.availableMemoryMb < config.resourceLimits.minAvailableMemoryMb

    println("--- System Resources ---")
    println("CPU Load:         ${resources.cpuLoadPercent.toInt()}% (Limit: ${config.resourceLimits.maxCpuLoadPercent}%) ${if (cpuExceeded) "[LIMIT EXCEEDED]" else "[OK]"}")
    println("Available Memory: ${resources.availableMemoryMb} MB (Limit: ${config.resourceLimits.minAvailableMemoryMb} MB) ${if (memExceeded) "[LIMIT EXCEEDED]" else "[OK]"}")
    println("Total Memory:     ${resources.totalMemoryMb} MB")
    println("GPU Available:    ${if (resources.gpuAvailable) "Yes" else "No"}")
    
    if (cpuExceeded || memExceeded) {
        println("\nWARNING: Some resources are above limits. Warmup might be deferred.")
    } else {
        println("\nResources are within limits. System is ready for warmup.")
    }
}
