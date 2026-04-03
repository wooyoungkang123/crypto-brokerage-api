package com.sofi.crypto.compliance

import com.sofi.crypto.entity.*
import com.sofi.crypto.exception.VelocityLimitExceededException
import com.sofi.crypto.repository.ComplianceEventRepository
import com.sofi.crypto.repository.LedgerRepository
import com.sofi.crypto.service.PriceFeedService
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.*
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

class VelocityCheckerTest {

    private val ledgerRepository = mock<LedgerRepository>()
    private val complianceEventRepository = mock<ComplianceEventRepository>()
    private val priceFeedService = mock<PriceFeedService>()

    private val velocityChecker = VelocityChecker(
        ledgerRepository, complianceEventRepository, priceFeedService
    )

    private val user = User(
        id = UUID.randomUUID(),
        email = "alice@example.com",
        name = "Alice",
        passwordHash = "hash",
        kycStatus = KycStatus.VERIFIED
    )

    @Test
    fun `should pass when rolling total is under limit`() {
        whenever(priceFeedService.getPrice(Asset.BTC)).thenReturn(BigDecimal("50000"))
        whenever(ledgerRepository.sumDebitsInUsdSince(any(), any(), any())).thenReturn(BigDecimal("1000"))

        // 0.1 BTC * $50,000 = $5,000; rolling $1,000 + $5,000 = $6,000 < $10,000 limit
        velocityChecker.check(user, Asset.BTC, BigDecimal("0.1"), UUID.randomUUID())

        verify(complianceEventRepository, never()).save(any())
    }

    @Test
    fun `should throw and log event when velocity limit exceeded`() {
        whenever(priceFeedService.getPrice(Asset.BTC)).thenReturn(BigDecimal("50000"))
        // Already used $8,000 today
        whenever(ledgerRepository.sumDebitsInUsdSince(any(), any(), any())).thenReturn(BigDecimal("8000"))
        whenever(complianceEventRepository.save(any())).thenAnswer { it.arguments[0] }

        // 0.1 BTC * $50,000 = $5,000; $8,000 + $5,000 = $13,000 > $10,000
        assertThrows<VelocityLimitExceededException> {
            velocityChecker.check(user, Asset.BTC, BigDecimal("0.1"), UUID.randomUUID())
        }

        verify(complianceEventRepository).save(
            argThat { eventType == ComplianceEventType.VELOCITY_LIMIT_EXCEEDED }
        )
    }

    @Test
    fun `should pass when rolling total exactly equals limit`() {
        whenever(priceFeedService.getPrice(Asset.USDC)).thenReturn(BigDecimal("1"))
        // Rolling $9,500 + $500 = exactly $10,000 — should pass (not strictly greater)
        whenever(ledgerRepository.sumDebitsInUsdSince(any(), any(), any())).thenReturn(BigDecimal("9500"))

        velocityChecker.check(user, Asset.USDC, BigDecimal("500"), UUID.randomUUID())

        verify(complianceEventRepository, never()).save(any())
    }
}
