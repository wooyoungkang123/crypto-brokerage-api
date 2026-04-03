package com.sofi.crypto.entity

import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "audit_log")
data class AuditLog(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(name = "entity_type", nullable = false)
    val entityType: String,

    @Column(name = "entity_id", nullable = false)
    val entityId: UUID,

    @Column(nullable = false)
    val action: String,

    @Column(name = "actor_id")
    val actorId: UUID? = null,

    @Column(columnDefinition = "jsonb")
    val payload: String? = null,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant = Instant.now()
)
