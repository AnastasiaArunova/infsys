package ru.sirius.kii.domain

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

enum class ArtifactType { CODING_STANDARD, API_DOCUMENTATION, DESIGN_PATTERN, FORBIDDEN_PATTERN }

@Table(schema = "context_gate", name = "knowledge_artifact")
data class KnowledgeArtifact(
    @Id val id: Long = 0,
    val type: String,
    val content: String,
    val relevanceTags: String = "",
    val version: Int = 1,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val active: Boolean = true
)
