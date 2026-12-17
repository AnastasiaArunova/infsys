package ru.sirius.kii.domain

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

@Table(schema = "context_gate", name = "context_template")
data class ContextTemplate(
    @Id val id: Long = 0,
    val name: String,
    val content: String,
    val tags: String = "",
    val version: Int = 1,
    val createdBy: String,
    val active: Boolean = true,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
