package ru.sirius.kii.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.sirius.kii.domain.ContextTemplate
import ru.sirius.kii.repository.ContextTemplateRepository
import java.time.LocalDateTime

/**
 * Управление шаблонами контекста и сборка обогащённого промпта (З-1, З-3).
 */
@Service
class ContextService(private val templateRepo: ContextTemplateRepository) {

    /**
     * Выбирает релевантный шаблон по ключевым словам запроса и собирает промпт (З-1).
     * Возвращает: enrichedQuery и id применённого шаблона.
     */
    fun buildEnrichedQuery(rawQuery: String): Pair<String, Long?> {
        val keywords = rawQuery.lowercase().split(Regex("\\s+")).filter { it.length > 3 }

        val template = keywords.firstNotNullOfOrNull { keyword ->
            templateRepo.findActiveByTag(keyword).firstOrNull()
        } ?: templateRepo.findDefaultTemplate()

        return if (template != null) {
            val enriched = """
                |[КОРПОРАТИВНЫЙ КОНТЕКСТ: ${template.name}]
                |${template.content}
                |
                |[ЗАПРОС РАЗРАБОТЧИКА]
                |$rawQuery
            """.trimMargin()
            Pair(enriched, template.id)
        } else {
            Pair(rawQuery, null)
        }
    }

    // --- Admin operations (З-3) ---

    @Transactional
    fun createTemplate(name: String, content: String, tags: String, createdBy: String): ContextTemplate {
        val existing = templateRepo.findByNameAndActiveTrue(name)
        require(existing == null) { "Шаблон с именем '$name' уже существует и активен" }

        return templateRepo.save(
            ContextTemplate(name = name, content = content, tags = tags, createdBy = createdBy)
        )
    }

    @Transactional
    fun updateTemplate(id: Long, content: String, tags: String, updatedBy: String): ContextTemplate {
        val old = templateRepo.findById(id).orElseThrow { IllegalArgumentException("Шаблон #$id не найден") }

        templateRepo.save(old.copy(active = false, updatedAt = LocalDateTime.now()))

        return templateRepo.save(
            ContextTemplate(
                name = old.name, content = content, tags = tags,
                createdBy = updatedBy, version = old.version + 1,
                active = true, updatedAt = LocalDateTime.now()
            )
        )
    }

    @Transactional
    fun deactivateTemplate(id: Long): ContextTemplate {
        val template = templateRepo.findById(id).orElseThrow { IllegalArgumentException("Шаблон #$id не найден") }
        return templateRepo.save(template.copy(active = false, updatedAt = LocalDateTime.now()))
    }

    fun getAllActiveTemplates(): List<ContextTemplate> = templateRepo.findAllActive()
}
