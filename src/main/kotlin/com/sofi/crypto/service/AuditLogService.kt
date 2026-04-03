package com.sofi.crypto.service

import com.sofi.crypto.entity.AuditLog
import com.sofi.crypto.repository.AuditLogRepository
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class AuditLogService(
    private val auditLogRepository: AuditLogRepository,
    private val objectMapper: ObjectMapper
) {

    fun log(entityType: String, entityId: UUID, action: String, actorId: UUID? = null, payload: Any? = null) {
        val payloadJson = payload?.let { objectMapper.writeValueAsString(it) }
        auditLogRepository.save(
            AuditLog(
                entityType = entityType,
                entityId = entityId,
                action = action,
                actorId = actorId,
                payload = payloadJson
            )
        )
    }
}
