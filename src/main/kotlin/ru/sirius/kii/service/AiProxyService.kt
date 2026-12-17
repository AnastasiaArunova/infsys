package ru.sirius.kii.service

import com.fasterxml.jackson.databind.ObjectMapper
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.concurrent.TimeUnit

/**
 * Проксирует обогащённый запрос к self-hosted AI-модели (Ollama) (процесс шлюза).
 * Соединение только с localhost:11434 (Т-2, У-1).
 */
@Service
class AiProxyService(
    private val objectMapper: ObjectMapper,
    @Value("\${ollama.url:http://127.0.0.1:11434}") private val ollamaUrl: String,
    @Value("\${ollama.model:mistral:7b}") private val ollamaModel: String
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json".toMediaType()

    data class OllamaResponse(val response: String, val done: Boolean)

    /**
     * Отправляет enrichedQuery в Ollama и возвращает ответ.
     * Бросает исключение при недоступности модели (режим деградации — 503).
     */
    fun generate(enrichedQuery: String): String {
        val body = objectMapper.writeValueAsString(
            mapOf(
                "model" to ollamaModel,
                "prompt" to enrichedQuery,
                "stream" to false
            )
        )
        val request = Request.Builder()
            .url("$ollamaUrl/api/generate")
            .post(body.toRequestBody(jsonMedia))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw RuntimeException("Ollama вернул ${response.code}: ${response.message}")
            }
            val responseBody = response.body?.string()
                ?: throw RuntimeException("Пустой ответ от Ollama")
            val ollamaResp = objectMapper.readValue(responseBody, OllamaResponse::class.java)
            return ollamaResp.response
        }
    }
}
