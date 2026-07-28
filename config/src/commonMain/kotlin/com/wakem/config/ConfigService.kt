package com.wakem.config

import com.wakem.core.GlobalConfig
import com.wakem.platform.getPlatform
import com.wakem.storage.getStorageService
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

interface ConfigService {
    fun getConfig(): GlobalConfig
    fun saveConfig(config: GlobalConfig)
}

class ConfigServiceImpl : ConfigService {
    private val platform = getPlatform()
    private val storage = getStorageService()
    private val json = Json { 
        prettyPrint = true 
        ignoreUnknownKeys = true
    }
    private val configPath = "${platform.wakemDir}/config.json"

    override fun getConfig(): GlobalConfig {
        val content = storage.load(configPath) ?: return GlobalConfig()
        return try {
            json.decodeFromString<GlobalConfig>(content)
        } catch (e: Exception) {
            GlobalConfig()
        }
    }

    override fun saveConfig(config: GlobalConfig) {
        val content = json.encodeToString(config)
        storage.save(configPath, content)
    }
}
