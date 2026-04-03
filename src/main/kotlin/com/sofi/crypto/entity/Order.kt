package com.sofi.crypto.entity

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

enum class OrderSide { BUY, SELL }
enum class OrderStatus { PENDING, FILLED, FAILED }

@Entity
@Table(name = "orders")
data class Order(
    @Id
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val asset: Asset,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    val side: OrderSide,

    @Column(nullable = false, precision = 28, scale = 8)
    val quantity: BigDecimal,

    @Column(name = "price_usd", nullable = false, precision = 18, scale = 2)
    val priceUsd: BigDecimal,

    @Column(name = "total_usd", nullable = false, precision = 18, scale = 2)
    val totalUsd: BigDecimal,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: OrderStatus = OrderStatus.PENDING,

    @Column(name = "failure_reason")
    var failureReason: String? = null,

    @Column(name = "idempotency_key", unique = true)
    val idempotencyKey: String? = null,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant = Instant.now(),

    @Column(name = "filled_at")
    var filledAt: Instant? = null
)
