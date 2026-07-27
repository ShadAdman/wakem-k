package com.warmly.runtime

import com.warmly.core.Prompt
import com.warmly.core.Prediction
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive

interface AIRuntime {
    suspend fun checkHealth(): Boolean
    suspend fun listModels(): List<String>
    /**
     * Triggers a model load into memory.
     * @param model The name of the model to warm up.
     * @param keepAlive How long to keep the model in memory. Use -1 for infinity, 0 to unload.
     * @param wait If true, waits for the model to be fully loaded before returning.
     */
    suspend fun warmup(model: String, keepAlive: String = "-1", wait: Boolean = true): Boolean
    suspend fun predict(prompt: Prompt): Prediction
}

class OllamaRuntime(private val baseUrl: String) : AIRuntime {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json { 
                ignoreUnknownKeys = true 
            })
        }
    }

    override suspend fun checkHealth(): Boolean {
        return try {
            val response = client.get("$baseUrl/api/version")
            response.status == HttpStatusCode.OK
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun listModels(): List<String> {
        return try {
            val response = client.get("$baseUrl/api/tags")
            if (response.status == HttpStatusCode.OK) {
                val tags: OllamaTags = response.body()
                tags.models.map { it.name }
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun warmup(model: String, keepAlive: String, wait: Boolean): Boolean {
        return try {
            val keepAliveValue = try {
                JsonPrimitive(keepAlive.toInt())
            } catch (e: Exception) {
                JsonPrimitive(keepAlive)
            }

            val request = OllamaGenerateRequest(
                model = model, 
                prompt = "", 
                stream = false, 
                keep_alive = keepAliveValue
            )

            if (wait) {
                val response = client.post("$baseUrl/api/generate") {
                    contentType(ContentType.Application.Json)
                    setBody(request)
                }
                response.status == HttpStatusCode.OK
            } else {
                // Fire and forget: trigger the load but don't wait for completion.
                // We use preparePost to start the request but don't read the body.
                client.preparePost("$baseUrl/api/generate") {
                    contentType(ContentType.Application.Json)
                    setBody(request)
                }.execute {
                    // Just reaching here means the request was sent.
                    it.status == HttpStatusCode.OK
                }
                true
            }
        } catch (e: Exception) {
            false
        }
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
