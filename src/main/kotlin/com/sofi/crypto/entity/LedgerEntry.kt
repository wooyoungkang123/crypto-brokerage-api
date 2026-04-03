package com.sofi.crypto.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

enum class EntryType { TRADE, TRANSFER, DEPOSIT, FEE }

@Entity
@Table(name = "ledger_entries")
data class LedgerEntry(
    @Id
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id", nullable = false)
    val wallet: Wallet,

    // Positive = credit, negative = debit
    @Column(nullable = false, precision = 28, scale = 8)
    val amount: BigDecimal,

    @Column(name = "balance_after", nullable = false, precision = 28, scale = 8)
    val balanceAfter: BigDecimal,

    @Enumerated(EnumType.STRING)
    @Column(name = "entry_type", nullable = false)
    val entryType: EntryType,

    @Column(name = "reference_id", nullable = false)
    val referenceId: UUID,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant = Instant.now()
)
