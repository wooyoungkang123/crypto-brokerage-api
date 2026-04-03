package com.sofi.crypto.dto.response

import com.sofi.crypto.entity.ComplianceEvent
import com.sofi.crypto.entity.ComplianceEventType
import java.time.Instant
import java.util.UUID

data class ComplianceEventResponse(
    val id: UUID,
    val userId: UUID,
    val eventType: ComplianceEventType,
    val referenceId: UUID?,
    val details: String?,
    val createdAt: Instant
) {
    companion object {
        fun from(event: ComplianceEvent) = ComplianceEventResponse(
            id = event.id,
            userId = event.user.id,
            eventType = event.eventType,
            referenceId = event.referenceId,
            details = event.details,
            createdAt = event.createdAt
        )
    }
}
