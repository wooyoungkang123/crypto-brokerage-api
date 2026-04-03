package com.sofi.crypto.entity

import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

enum class KycStatus { PENDING, VERIFIED, REJECTED }

@Entity
@Table(name = "users")
data class User(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(unique = true, nullable = false)
    val email: String,

    @Column(nullable = false)
    val name: String,

    @Column(name = "password_hash", nullable = false)
    val passwordHash: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "kyc_status", nullable = false)
    var kycStatus: KycStatus = KycStatus.PENDING,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant = Instant.now()
)
