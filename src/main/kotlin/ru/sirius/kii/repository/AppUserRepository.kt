package ru.sirius.kii.repository

import org.springframework.data.jdbc.repository.query.Query
import org.springframework.data.repository.CrudRepository
import ru.sirius.kii.domain.AppUser

interface AppUserRepository : CrudRepository<AppUser, Long> {

    @Query("SELECT * FROM context_gate.app_user WHERE login = :login AND active = true LIMIT 1")
    fun findByLoginAndActiveTrue(login: String): AppUser?
}
