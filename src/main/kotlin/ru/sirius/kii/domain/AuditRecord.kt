package ru.sirius.kii.domain

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

// INSERT-only: не предоставляем метод update (У-5, З-4)
@Table(schema = "context_gate", name = "audit_record")
data class AuditRecord(
    @Id val id: Long = 0,
    val requestId: Long? = null,
    val userId: String,
    val action: String,
    val filteredSensitive: Boolean = false,
    val details: String? = null,
    val timestamp: LocalDateTime = LocalDateTime.now()
)
