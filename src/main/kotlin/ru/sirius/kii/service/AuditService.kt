package ru.sirius.kii.service

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.sirius.kii.domain.AiRequest
import ru.sirius.kii.domain.AuditRecord
import ru.sirius.kii.repository.AiRequestRepository
import ru.sirius.kii.repository.AuditRecordRepository
import java.security.MessageDigest
import java.time.LocalDateTime

/**
 * Запись аудит-журнала (З-4) и просмотр метрик (З-5).
 * rawQuery хранится только как SHA-256 хеш (Т-6, У-5).
 */
@Service
class AuditService(
    private val aiRequestRepo: AiRequestRepository,
    private val auditRepo: AuditRecordRepository,
    private val jdbc: NamedParameterJdbcTemplate
) {

    @Transactional
    fun recordRequest(
        userId: String,
        rawQuery: String,
        enrichedQuery: String?,
        aiResponse: String?,
        filteredSensitive: Boolean,
        appliedTemplateId: Long?,
        durationMs: Long
    ): AiRequest {
        val request = aiRequestRepo.save(
            AiRequest(
                userId = userId,
                rawQueryHash = sha256(rawQuery),
                enrichedQuery = enrichedQuery,
                aiResponse = aiResponse,
                filteredSensitive = filteredSensitive,
                appliedTemplateId = appliedTemplateId,
                durationMs = durationMs
            )
        )
        auditRepo.save(
            AuditRecord(
                requestId = request.id,
                userId = userId,
                action = if (filteredSensitive) "QUERY_FILTERED" else "QUERY_PROCESSED",
                filteredSensitive = filteredSensitive
            )
        )
        return request
    }

    @Transactional
    fun recordError(userId: String, action: String, details: String) {
        auditRepo.save(AuditRecord(userId = userId, action = action, details = details))
    }

    fun getAuditRecords(from: LocalDateTime, to: LocalDateTime, userId: String?): List<Map<String, Any?>> {
        val sql = if (userId != null) {
            """SELECT id, request_id, user_id, action, filtered_sensitive, details, timestamp
               FROM context_gate.audit_record
               WHERE timestamp BETWEEN :from AND :to AND user_id = :userId
               ORDER BY timestamp DESC"""
        } else {
            """SELECT id, request_id, user_id, action, filtered_sensitive, details, timestamp
               FROM context_gate.audit_record
               WHERE timestamp BETWEEN :from AND :to
               ORDER BY timestamp DESC"""
        }
        val params = mutableMapOf<String, Any>("from" to from, "to" to to)
        if (userId != null) params["userId"] = userId
        return jdbc.queryForList(sql, params)
    }

    fun getMetrics(from: LocalDateTime, to: LocalDateTime): Map<String, Any> {
        val params = mapOf("from" to from, "to" to to)

        val total = jdbc.queryForObject(
            "SELECT COUNT(*) FROM context_gate.ai_request WHERE timestamp BETWEEN :from AND :to",
            params, Long::class.java
        ) ?: 0L

        val filtered = jdbc.queryForObject(
            """SELECT COUNT(*) FROM context_gate.ai_request
               WHERE timestamp BETWEEN :from AND :to AND filtered_sensitive = true""",
            params, Long::class.java
        ) ?: 0L

        val topTemplates = jdbc.queryForList(
            """SELECT applied_template_id, COUNT(*) AS cnt
               FROM context_gate.ai_request
               WHERE timestamp BETWEEN :from AND :to AND applied_template_id IS NOT NULL
               GROUP BY applied_template_id ORDER BY cnt DESC LIMIT 5""",
            params
        )

        return mapOf(
            "totalRequests" to total,
            "filteredCount" to filtered,
            "topTemplates" to topTemplates,
            "periodFrom" to from,
            "periodTo" to to
        )
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
