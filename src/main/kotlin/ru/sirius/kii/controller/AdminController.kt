package ru.sirius.kii.controller

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import ru.sirius.kii.domain.ContextTemplate
import ru.sirius.kii.service.AuditService
import ru.sirius.kii.service.ContextService
import java.time.LocalDateTime

/**
 * Admin API: управление шаблонами контекста (З-3) и просмотр аудита (З-5).
 * Доступен только ролям KNOWLEDGE_ADMIN и SECURITY_ANALYST (Т-5, У-3).
 */
@RestController
@RequestMapping("/admin/api/v1")
class AdminController(
    private val contextService: ContextService,
    private val auditService: AuditService
) {

    // --- Шаблоны контекста (З-3) ---

    data class TemplateRequest(
        @field:NotBlank val name: String = "",
        @field:NotBlank @field:Size(max = 50000) val content: String = "",
        @field:Size(max = 500) val tags: String = ""
    )

    @GetMapping("/templates")
    @PreAuthorize("hasAnyRole('KNOWLEDGE_ADMIN', 'SECURITY_ANALYST')")
    fun listTemplates(): List<ContextTemplate> = contextService.getAllActiveTemplates()

    @PostMapping("/templates")
    @PreAuthorize("hasRole('KNOWLEDGE_ADMIN')")
    fun createTemplate(
        @Valid @RequestBody req: TemplateRequest,
        auth: Authentication
    ): ResponseEntity<ContextTemplate> {
        val template = contextService.createTemplate(req.name, req.content, req.tags, auth.name)
        return ResponseEntity.status(HttpStatus.CREATED).body(template)
    }

    @PutMapping("/templates/{id}")
    @PreAuthorize("hasRole('KNOWLEDGE_ADMIN')")
    fun updateTemplate(
        @PathVariable id: Long,
        @Valid @RequestBody req: TemplateRequest,
        auth: Authentication
    ): ResponseEntity<ContextTemplate> {
        return try {
            val template = contextService.updateTemplate(id, req.content, req.tags, auth.name)
            ResponseEntity.ok(template)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.notFound().build()
        }
    }

    @DeleteMapping("/templates/{id}")
    @PreAuthorize("hasRole('KNOWLEDGE_ADMIN')")
    fun deactivateTemplate(@PathVariable id: Long): ResponseEntity<ContextTemplate> {
        return try {
            ResponseEntity.ok(contextService.deactivateTemplate(id))
        } catch (e: IllegalArgumentException) {
            ResponseEntity.notFound().build()
        }
    }

    // --- Аудит-журнал (З-5) ---

    @GetMapping("/audit")
    @PreAuthorize("hasRole('SECURITY_ANALYST')")
    fun getAuditRecords(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) dateFrom: LocalDateTime,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) dateTo: LocalDateTime,
        @RequestParam(required = false) userId: String?
    ) = auditService.getAuditRecords(dateFrom, dateTo, userId)

    @GetMapping("/audit/metrics")
    @PreAuthorize("hasRole('SECURITY_ANALYST')")
    fun getMetrics(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) dateFrom: LocalDateTime,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) dateTo: LocalDateTime
    ) = auditService.getMetrics(dateFrom, dateTo)
}
