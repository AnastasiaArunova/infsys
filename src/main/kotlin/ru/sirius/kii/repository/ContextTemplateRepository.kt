package ru.sirius.kii.repository

import org.springframework.data.jdbc.repository.query.Query
import org.springframework.data.repository.CrudRepository
import ru.sirius.kii.domain.ContextTemplate

interface ContextTemplateRepository : CrudRepository<ContextTemplate, Long> {

    @Query("SELECT * FROM context_gate.context_template WHERE active = true ORDER BY name")
    fun findAllActive(): List<ContextTemplate>

    @Query("SELECT * FROM context_gate.context_template WHERE name = :name AND active = true LIMIT 1")
    fun findByNameAndActiveTrue(name: String): ContextTemplate?

    @Query("""
        SELECT * FROM context_gate.context_template
        WHERE active = true AND (:tag = '' OR tags ILIKE '%' || :tag || '%')
        ORDER BY version DESC
    """)
    fun findActiveByTag(tag: String): List<ContextTemplate>

    @Query("SELECT * FROM context_gate.context_template WHERE name = 'default' AND active = true LIMIT 1")
    fun findDefaultTemplate(): ContextTemplate?
}
