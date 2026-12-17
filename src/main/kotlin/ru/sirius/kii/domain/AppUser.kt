package ru.sirius.kii.domain

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table

enum class UserRole { DEVELOPER, KNOWLEDGE_ADMIN, SECURITY_ANALYST }

@Table(schema = "context_gate", name = "app_user")
data class AppUser(
    @Id val id: Long = 0,
    val login: String,
    val role: String,
    val department: String? = null,
    val active: Boolean = true
)
