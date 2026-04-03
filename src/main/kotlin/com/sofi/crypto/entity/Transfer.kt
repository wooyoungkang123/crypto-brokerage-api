package com.sofi.crypto.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

enum class TransferStatus { PENDING, COMPLETED, FAILED, FLAGGED }

@Entity
@Table(name = "transfers")
data class Transfer(
    @Id
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_wallet_id", nullable = false)
    val senderWallet: Wallet,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_wallet_id", nullable = false)
    val receiverWallet: Wallet,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val asset: Asset,

    @Column(nullable = false, precision = 28, scale = 8)
    val amount: BigDecimal,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: TransferStatus = TransferStatus.PENDING,

    @Column(name = "failure_reason")
    var failureReason: String? = null,

    @Column(name = "idempotency_key", unique = true)
    val idempotencyKey: String? = null,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant = Instant.now()
)
