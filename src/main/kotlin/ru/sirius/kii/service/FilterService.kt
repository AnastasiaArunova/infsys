package ru.sirius.kii.service

import org.springframework.stereotype.Service

/**
 * Фильтрация чувствительных паттернов перед отправкой в AI-модель (З-2, У-5, Т-6).
 * Маскирует совпавшие фрагменты строкой [FILTERED].
 */
@Service
class FilterService {

    // Классы чувствительных паттернов
    private val sensitivePatterns = listOf(
        Regex("""(?i)password\s*=\s*\S+"""),
        Regex("""(?i)passwd\s*=\s*\S+"""),
        Regex("""(?i)secret\s*=\s*\S+"""),
        Regex("""Bearer\s+[A-Za-z0-9\-._~+/]+=*"""),
        Regex("""AKIA[0-9A-Z]{16}"""),                     // AWS Access Key
        Regex("""(?i)api[_-]?key\s*[=:]\s*\S+"""),
        Regex("""(?i)token\s*[=:]\s*\S+"""),
        Regex("""(?i)Authorization:\s*Basic\s+\S+"""),
    )

    data class FilterResult(
        val filteredQuery: String,
        val sensitiveDetected: Boolean
    )

    fun filter(rawQuery: String): FilterResult {
        var result = rawQuery
        var detected = false
        for (pattern in sensitivePatterns) {
            if (pattern.containsMatchIn(result)) {
                detected = true
                result = pattern.replace(result, "[FILTERED]")
            }
        }
        return FilterResult(filteredQuery = result, sensitiveDetected = detected)
    }
}
