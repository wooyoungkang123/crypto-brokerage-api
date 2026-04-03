package com.sofi.crypto.entity

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "blocklist")
data class Blocklist(
    @Id
    val address: String,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant = Instant.now()
)
