package com.sofi.crypto.service

import com.sofi.crypto.compliance.ComplianceService
import com.sofi.crypto.entity.*
import com.sofi.crypto.exception.KycNotVerifiedException
import com.sofi.crypto.repository.OrderRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.*
import java.math.BigDecimal
import java.util.UUID

class OrderServiceTest {

    private val userService = mock<UserService>()
    private val walletService = mock<WalletService>()
    private val ledgerService = mock<LedgerService>()
    private val priceFeedService = mock<PriceFeedService>()
    private val complianceService = mock<ComplianceService>()
    private val auditLogService = mock<AuditLogService>()
    private val orderRepository = mock<OrderRepository>()

    private val orderService = OrderService(
        userService, walletService, ledgerService, priceFeedService,
        complianceService, auditLogService, orderRepository
    )

    private val userId = UUID.randomUUID()
    private val user = User(
        id = userId, email = "dave@example.com", name = "Dave",
        passwordHash = "hash", kycStatus = KycStatus.VERIFIED
    )
    private val usdcWallet = Wallet(user = user, asset = Asset.USDC, address = "0xdaveusdcsofi")
    private val btcWallet = Wallet(user = user, asset = Asset.BTC, address = "1daveBTCsofi")

    @Test
    fun `buy order should debit USDC and credit BTC`() {
        whenever(userService.getUser(userId)).thenReturn(user)
        whenever(userService.assertVerified(userId)).then { }
        whenever(priceFeedService.getPrice(Asset.BTC)).thenReturn(BigDecimal("60000"))
        whenever(walletService.getWalletForUser(userId, Asset.USDC)).thenReturn(usdcWallet)
        whenever(walletService.getWalletForUser(userId, Asset.BTC)).thenReturn(btcWallet)
        whenever(complianceService.checkOrder(any(), any(), any(), any())).then { }
        val savedOrder = Order(
            user = user, asset = Asset.BTC, side = OrderSide.BUY,
            quantity = BigDecimal("0.1"), priceUsd = BigDecimal("60000"), totalUsd = BigDecimal("6000.00")
        )
        whenever(orderRepository.save(any())).thenReturn(savedOrder)
        whenever(ledgerService.debit(any(), any(), any(), any())).thenAnswer { mock() }
        whenever(ledgerService.credit(any(), any(), any(), any())).thenAnswer { mock() }

        val order = orderService.placeOrder(userId, Asset.BTC, OrderSide.BUY, BigDecimal("0.1"))

        verify(ledgerService).debit(eq(usdcWallet), eq(BigDecimal("6000.00")), any(), eq(EntryType.TRADE))
        verify(ledgerService).credit(eq(btcWallet), eq(BigDecimal("0.1")), any(), eq(EntryType.TRADE))
    }

    @Test
    fun `should throw KycNotVerifiedException for unverified user`() {
        whenever(userService.assertVerified(userId)).thenThrow(KycNotVerifiedException(userId.toString()))

        assertThrows<KycNotVerifiedException> {
            orderService.placeOrder(userId, Asset.BTC, OrderSide.BUY, BigDecimal("0.1"))
        }
    }

    @Test
    fun `sell order should debit BTC and credit USDC`() {
        whenever(userService.getUser(userId)).thenReturn(user)
        whenever(userService.assertVerified(userId)).then { }
        whenever(priceFeedService.getPrice(Asset.ETH)).thenReturn(BigDecimal("3000"))
        val ethWallet = Wallet(user = user, asset = Asset.ETH, address = "0xdaveethsofi")
        whenever(walletService.getWalletForUser(userId, Asset.ETH)).thenReturn(ethWallet)
        whenever(walletService.getWalletForUser(userId, Asset.USDC)).thenReturn(usdcWallet)
        whenever(complianceService.checkOrder(any(), any(), any(), any())).then { }
        val savedOrder = Order(
            user = user, asset = Asset.ETH, side = OrderSide.SELL,
            quantity = BigDecimal("1"), priceUsd = BigDecimal("3000"), totalUsd = BigDecimal("3000.00")
        )
        whenever(orderRepository.save(any())).thenReturn(savedOrder)
        whenever(ledgerService.debit(any(), any(), any(), any())).thenAnswer { mock() }
        whenever(ledgerService.credit(any(), any(), any(), any())).thenAnswer { mock() }

        orderService.placeOrder(userId, Asset.ETH, OrderSide.SELL, BigDecimal("1"))

        verify(ledgerService).debit(eq(ethWallet), eq(BigDecimal("1")), any(), eq(EntryType.TRADE))
        verify(ledgerService).credit(eq(usdcWallet), eq(BigDecimal("3000.00")), any(), eq(EntryType.TRADE))
    }
}
