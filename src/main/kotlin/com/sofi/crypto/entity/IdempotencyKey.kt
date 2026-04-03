package com.sofi.crypto.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "idempotency_keys")
data class IdempotencyKey(
    @Id
    val key: String,

    @Column(name = "response_body", columnDefinition = "jsonb", nullable = false)
    val responseBody: String,

    @Column(name = "status_code", nullable = false)
    val statusCode: Int,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant = Instant.now()
)
