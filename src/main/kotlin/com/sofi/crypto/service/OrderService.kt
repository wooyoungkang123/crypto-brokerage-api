package com.sofi.crypto.service

import com.sofi.crypto.compliance.ComplianceService
import com.sofi.crypto.entity.*
import com.sofi.crypto.exception.OrderNotFoundException
import com.sofi.crypto.repository.OrderRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Service
class OrderService(
    private val userService: UserService,
    private val walletService: WalletService,
    private val ledgerService: LedgerService,
    private val priceFeedService: PriceFeedService,
    private val complianceService: ComplianceService,
    private val auditLogService: AuditLogService,
    private val orderRepository: OrderRepository
) {

    fun getOrder(orderId: UUID): Order =
        orderRepository.findById(orderId).orElseThrow { OrderNotFoundException(orderId.toString()) }

    fun getOrdersForUser(userId: UUID): List<Order> {
        val user = userService.getUser(userId)
        return orderRepository.findAllByUserOrderByCreatedAtDesc(user)
    }

    @Transactional
    fun placeOrder(
        userId: UUID,
        asset: Asset,
        side: OrderSide,
        quantity: BigDecimal,
        idempotencyKey: String? = null
    ): Order {
        // Idempotency: return existing order if key already used
        if (idempotencyKey != null) {
            orderRepository.findByIdempotencyKey(idempotencyKey)?.let { return it }
        }

        userService.assertVerified(userId)
        val user = userService.getUser(userId)
        val priceUsd = priceFeedService.getPrice(asset)
        val totalUsd = (quantity * priceUsd).setScale(2, java.math.RoundingMode.HALF_UP)

        val order = orderRepository.save(
            Order(
                user = user,
                asset = asset,
                side = side,
                quantity = quantity,
                priceUsd = priceUsd,
                totalUsd = totalUsd,
                idempotencyKey = idempotencyKey
            )
        )

        try {
            // Compliance: velocity check on the USD value being exchanged
            complianceService.checkOrder(user, Asset.USDC, totalUsd, order.id)

            when (side) {
                OrderSide.BUY -> executeBuy(user, asset, quantity, totalUsd, order.id)
                OrderSide.SELL -> executeSell(user, asset, quantity, totalUsd, order.id)
            }

            order.status = OrderStatus.FILLED
            order.filledAt = Instant.now()
            auditLogService.log("ORDER", order.id, "FILLED", userId, mapOf("asset" to asset, "side" to side, "quantity" to quantity, "totalUsd" to totalUsd))

        } catch (ex: Exception) {
            order.status = OrderStatus.FAILED
            order.failureReason = ex.message
            throw ex
        } finally {
            orderRepository.save(order)
        }

        return order
    }

    private fun executeBuy(user: User, asset: Asset, quantity: BigDecimal, totalUsd: BigDecimal, orderId: UUID) {
        val usdcWallet = walletService.getWalletForUser(user.id, Asset.USDC)
        val cryptoWallet = walletService.getWalletForUser(user.id, asset)

        ledgerService.debit(usdcWallet, totalUsd, orderId, EntryType.TRADE)
        ledgerService.credit(cryptoWallet, quantity, orderId, EntryType.TRADE)
    }

    private fun executeSell(user: User, asset: Asset, quantity: BigDecimal, totalUsd: BigDecimal, orderId: UUID) {
        val cryptoWallet = walletService.getWalletForUser(user.id, asset)
        val usdcWallet = walletService.getWalletForUser(user.id, Asset.USDC)

        ledgerService.debit(cryptoWallet, quantity, orderId, EntryType.TRADE)
        ledgerService.credit(usdcWallet, totalUsd, orderId, EntryType.TRADE)
    }
}
