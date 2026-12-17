package ru.sirius.kii.domain

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

// rawQuery хранится только как SHA-256 хеш (Т-6, У-5)
@Table(schema = "context_gate", name = "ai_request")
data class AiRequest(
    @Id val id: Long = 0,
    val userId: String,
    val rawQueryHash: String? = null,
    val enrichedQuery: String? = null,
    val aiResponse: String? = null,
    val filteredSensitive: Boolean = false,
    val durationMs: Long? = null,
    val appliedTemplateId: Long? = null,
    val timestamp: LocalDateTime = LocalDateTime.now()
)
