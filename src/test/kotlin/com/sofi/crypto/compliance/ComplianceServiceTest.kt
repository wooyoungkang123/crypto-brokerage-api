package com.sofi.crypto.compliance

import com.sofi.crypto.entity.*
import com.sofi.crypto.exception.BlocklistedAddressException
import com.sofi.crypto.exception.InvalidAddressException
import com.sofi.crypto.repository.ComplianceEventRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.*
import java.math.BigDecimal
import java.util.UUID

class ComplianceServiceTest {

    private val velocityChecker = mock<VelocityChecker>()
    private val blocklistChecker = mock<BlocklistChecker>()
    private val flaggingRule = mock<FlaggingRule>()
    private val complianceEventRepository = mock<ComplianceEventRepository>()

    private val complianceService = ComplianceService(
        velocityChecker, blocklistChecker, flaggingRule, complianceEventRepository
    )

    private val user = User(
        id = UUID.randomUUID(),
        email = "bob@example.com",
        name = "Bob",
        passwordHash = "hash",
        kycStatus = KycStatus.VERIFIED
    )

    @Test
    fun `should reject invalid ETH address format`() {
        assertThrows<InvalidAddressException> {
            complianceService.checkTransfer(
                sender = user,
                destinationAddress = "not-a-valid-address",
                asset = Asset.ETH,
                amount = BigDecimal("1"),
                transferId = UUID.randomUUID()
            )
        }
        verify(blocklistChecker, never()).check(any(), any(), any())
    }

    @Test
    fun `should accept valid ETH address`() {
        whenever(blocklistChecker.check(any(), any(), any())).then { }
        whenever(velocityChecker.check(any(), any(), any(), any())).then { }
        whenever(flaggingRule.shouldFlag(any(), any(), any(), any())).thenReturn(false)

        val result = complianceService.checkTransfer(
            sender = user,
            destinationAddress = "0xabc123def456abc123def456abc123def456abc1",
            asset = Asset.ETH,
            amount = BigDecimal("0.5"),
            transferId = UUID.randomUUID()
        )

        assert(!result)
        verify(blocklistChecker).check(any(), any(), any())
        verify(velocityChecker).check(any(), any(), any(), any())
    }

    @Test
    fun `should propagate blocklist exception`() {
        whenever(blocklistChecker.check(any(), any(), any())).thenThrow(BlocklistedAddressException("0xBAD"))

        assertThrows<BlocklistedAddressException> {
            complianceService.checkTransfer(
                sender = user,
                destinationAddress = "0xabc123def456abc123def456abc123def456abc1",
                asset = Asset.ETH,
                amount = BigDecimal("0.1"),
                transferId = UUID.randomUUID()
            )
        }
        verify(velocityChecker, never()).check(any(), any(), any(), any())
    }

    @Test
    fun `should return true when flagging rule triggers`() {
        whenever(blocklistChecker.check(any(), any(), any())).then { }
        whenever(velocityChecker.check(any(), any(), any(), any())).then { }
        whenever(flaggingRule.shouldFlag(any(), any(), any(), any())).thenReturn(true)

        val result = complianceService.checkTransfer(
            sender = user,
            destinationAddress = "0xabc123def456abc123def456abc123def456abc1",
            asset = Asset.ETH,
            amount = BigDecimal("5"),
            transferId = UUID.randomUUID()
        )

        assert(result)
    }
}
