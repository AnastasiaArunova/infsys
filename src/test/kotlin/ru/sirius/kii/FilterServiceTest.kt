package ru.sirius.kii

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import ru.sirius.kii.service.FilterService

// Юнит-тест фильтра чувствительных данных (И-Н-1 / З-2)
class FilterServiceTest {

    private val filter = FilterService()

    @Test
    fun `query without sensitive patterns passes through unchanged`() {
        val result = filter.filter("как написать kotlin data class для пользователя")
        assertFalse(result.sensitiveDetected)
        assertEquals("как написать kotlin data class для пользователя", result.filteredQuery)
    }

    @Test
    fun `password pattern is filtered`() {
        val result = filter.filter("val conn = DriverManager.getConnection(url, password=SuperSecret123)")
        assertTrue(result.sensitiveDetected)
        assertFalse(result.filteredQuery.contains("SuperSecret123"))
        assertTrue(result.filteredQuery.contains("[FILTERED]"))
    }

    @Test
    fun `Bearer token is filtered`() {
        val result = filter.filter("Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.test.token")
        assertTrue(result.sensitiveDetected)
        assertFalse(result.filteredQuery.contains("eyJhbGciOiJIUzI1NiJ9"))
        assertTrue(result.filteredQuery.contains("[FILTERED]"))
    }

    @Test
    fun `api_key pattern is filtered`() {
        val result = filter.filter("val apiKey = \"abc123secretkey\"  // api_key: abc123secretkey")
        assertTrue(result.sensitiveDetected)
    }

    @Test
    fun `query with kotlin code but no secrets passes through`() {
        val query = """
            fun main() {
                val list = listOf(1, 2, 3)
                println(list.filter { it > 1 })
            }
        """.trimIndent()
        val result = filter.filter(query)
        assertFalse(result.sensitiveDetected)
    }
}
