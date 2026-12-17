package ru.sirius.kii.repository

import org.springframework.data.repository.CrudRepository
import ru.sirius.kii.domain.AiRequest

interface AiRequestRepository : CrudRepository<AiRequest, Long>
