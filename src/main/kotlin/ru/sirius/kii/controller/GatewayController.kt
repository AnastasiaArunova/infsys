package ru.sirius.kii.controller

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import ru.sirius.kii.service.AiProxyService
import ru.sirius.kii.service.AuditService
import ru.sirius.kii.service.ContextService
import ru.sirius.kii.service.FilterService

/**
 * Developer API — единая точка входа для разработчиков (З-1, З-2, З-4).
 * Роль DEVELOPER имеет доступ только к этому контроллеру.
 */
@RestController
@RequestMapping("/api/v1")
class GatewayController(
    private val filterService: FilterService,
    private val contextService: ContextService,
    private val aiProxyService: AiProxyService,
    private val auditService: AuditService
) {

    data class QueryRequest(
        @field:NotBlank(message = "userId не может быть пустым")
        val userId: String = "",

        @field:NotBlank(message = "query не может быть пустым")
        @field:Size(max = 4096, message = "query не может превышать 4096 символов")
        val query: String = ""
    )

    data class QueryResponse(
        val response: String,
        val filteredSensitive: Boolean,
        val appliedTemplateId: Long?
    )

    @PostMapping("/query")
    @PreAuthorize("hasAnyRole('DEVELOPER', 'KNOWLEDGE_ADMIN', 'SECURITY_ANALYST')")
    fun processQuery(@Valid @RequestBody request: QueryRequest): ResponseEntity<Any> {
        val startMs = System.currentTimeMillis()

        // З-2: Фильтрация чувствительных паттернов
        val filterResult = filterService.filter(request.query)
        val queryToProcess = filterResult.filteredQuery

        return try {
            // З-1: Обогащение запроса контекстом
            val (enrichedQuery, templateId) = contextService.buildEnrichedQuery(queryToProcess)

            // Проксирование в Ollama
            val aiResponse = aiProxyService.generate(enrichedQuery)

            val durationMs = System.currentTimeMillis() - startMs

            // З-4: Запись аудит-журнала
            auditService.recordRequest(
                userId = request.userId,
                rawQuery = request.query,
                enrichedQuery = enrichedQuery,
                aiResponse = aiResponse,
                filteredSensitive = filterResult.sensitiveDetected,
                appliedTemplateId = templateId,
                durationMs = durationMs
            )

            ResponseEntity.ok(
                QueryResponse(
                    response = aiResponse,
                    filteredSensitive = filterResult.sensitiveDetected,
                    appliedTemplateId = templateId
                )
            )
        } catch (e: RuntimeException) {
            auditService.recordError(
                userId = request.userId,
                action = "PROXY_UNAVAILABLE",
                details = e.message ?: "Ollama недоступна"
            )
            ResponseEntity.status(503).body(mapOf("error" to "AI-модель недоступна: ${e.message}"))
        }
    }
}
