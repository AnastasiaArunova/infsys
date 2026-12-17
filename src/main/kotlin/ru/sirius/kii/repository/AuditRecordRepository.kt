package ru.sirius.kii.repository

import org.springframework.data.repository.CrudRepository
import ru.sirius.kii.domain.AuditRecord

interface AuditRecordRepository : CrudRepository<AuditRecord, Long>
