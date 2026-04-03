package com.sofi.crypto.entity

import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

enum class ComplianceEventType {
    VELOCITY_LIMIT_EXCEEDED,
    LARGE_TRANSFER_FLAGGED,
    BLOCKLIST_HIT
}

@Entity
@Table(name = "compliance_events")
data class ComplianceEvent(
    @Id
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    val eventType: ComplianceEventType,

    @Column(name = "reference_id")
    val referenceId: UUID? = null,

    @Column(columnDefinition = "jsonb")
    val details: String? = null,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant = Instant.now()
)
