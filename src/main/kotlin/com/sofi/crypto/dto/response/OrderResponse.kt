package com.sofi.crypto.dto.response

import com.sofi.crypto.entity.*
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class OrderResponse(
    val id: UUID,
    val userId: UUID,
    val asset: Asset,
    val side: OrderSide,
    val quantity: BigDecimal,
    val priceUsd: BigDecimal,
    val totalUsd: BigDecimal,
    val status: OrderStatus,
    val failureReason: String?,
    val createdAt: Instant,
    val filledAt: Instant?
) {
    companion object {
        fun from(order: Order) = OrderResponse(
            id = order.id,
            userId = order.user.id,
            asset = order.asset,
            side = order.side,
            quantity = order.quantity,
            priceUsd = order.priceUsd,
            totalUsd = order.totalUsd,
            status = order.status,
            failureReason = order.failureReason,
            createdAt = order.createdAt,
            filledAt = order.filledAt
        )
    }
}
