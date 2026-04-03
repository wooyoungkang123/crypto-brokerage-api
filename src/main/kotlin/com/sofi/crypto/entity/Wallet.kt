package com.sofi.crypto.entity

import jakarta.persistence.*
import java.util.UUID

enum class Asset { BTC, ETH, USDC }

@Entity
@Table(
    name = "wallets",
    uniqueConstraints = [UniqueConstraint(columnNames = ["user_id", "asset"])]
)
data class Wallet(
    @Id
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val asset: Asset,

    @Column(unique = true, nullable = false)
    val address: String
)
