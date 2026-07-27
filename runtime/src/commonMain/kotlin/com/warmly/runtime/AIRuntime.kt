package com.warmly.runtime

import com.warmly.core.Prompt
import com.warmly.core.Prediction
import com.warmly.platform.getPlatform
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive

interface AIRuntime {
    suspend fun checkHealth(): Boolean
    suspend fun listModels(): List<String>
    suspend fun warmup(model: String, keepAlive: String = "-1", wait: Boolean = true): Boolean
    suspend fun predict(prompt: Prompt): Prediction
}

class OllamaRuntime(private val baseUrl: String) : AIRuntime {
    private val platform = getPlatform()
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json { 
                ignoreUnknownKeys = true 
            })
        }
    }

    override suspend fun checkHealth(): Boolean {
        // Try HTTP first
        try {
            val response = client.get("$baseUrl/api/version")
            if (response.status == HttpStatusCode.OK) return true
        } catch (e: Exception) {
            // Fallback to CLI
            val result = platform.executeCommand("ollama --version")
            return result?.contains("ollama version") == true
        }
        return false
    }

    override suspend fun listModels(): List<String> {
        // Try HTTP first
        try {
            val response = client.get("$baseUrl/api/tags")
            if (response.status == HttpStatusCode.OK) {
                val tags: OllamaTags = response.body()
                return tags.models.map { it.name }
            }
        } catch (e: Exception) {
            // Fallback to CLI
            val result = platform.executeCommand("ollama list")
            if (result != null) {
                // Parse ollama list output (skip header, take first column)
                return result.lines()
                    .drop(1)
                    .filter { it.isNotBlank() }
                    .map { it.split(" ").first() }
            }
        }
        return emptyList()
    }

    override suspend fun warmup(model: String, keepAlive: String, wait: Boolean): Boolean {
        // Try HTTP first
        try {
            val keepAliveValue = try {
                JsonPrimitive(keepAlive.toInt())
            } catch (e: Exception) {
                JsonPrimitive(keepAlive)
            }

            val requestBody = OllamaGenerateRequest(
                model = model, 
                prompt = "", 
                stream = false, 
                keep_alive = keepAliveValue
            )

            if (wait) {
                val response = client.post("$baseUrl/api/generate") {
                    contentType(ContentType.Application.Json)
                    setBody(requestBody)
                }
                if (response.status == HttpStatusCode.OK) return true
            } else {
                client.preparePost("$baseUrl/api/generate") {
                    contentType(ContentType.Application.Json)
                    setBody(requestBody)
                }.execute {
                    return@execute it.status == HttpStatusCode.OK
                }
                return true
            }
        } catch (e: Exception) {
            // Fallback to CLI: ollama run <model> "" (triggers load)
            // Note: keep_alive and wait aren't easily supported via simple CLI strings
            val result = platform.executeCommand("ollama run $model \"\"")
            return result != null
        }
        return false
    }

    override suspend fun predict(prompt: Prompt): Prediction {
        return Prediction(
            id = "pred_${prompt.id}",
            promptId = prompt.id,
            result = "Ollama prediction for: ${prompt.text}",
            timestamp = 0L
        )
    }
}
