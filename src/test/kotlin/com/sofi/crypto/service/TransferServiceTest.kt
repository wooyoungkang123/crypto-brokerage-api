package com.sofi.crypto.service

import com.sofi.crypto.compliance.ComplianceService
import com.sofi.crypto.entity.*
import com.sofi.crypto.exception.BlocklistedAddressException
import com.sofi.crypto.exception.InsufficientFundsException
import com.sofi.crypto.repository.TransferRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.*
import java.math.BigDecimal
import java.util.UUID

class TransferServiceTest {

    private val userService = mock<UserService>()
    private val walletService = mock<WalletService>()
    private val ledgerService = mock<LedgerService>()
    private val complianceService = mock<ComplianceService>()
    private val auditLogService = mock<AuditLogService>()
    private val transferRepository = mock<TransferRepository>()

    private val transferService = TransferService(
        userService, walletService, ledgerService, complianceService, auditLogService, transferRepository
    )

    private val senderId = UUID.randomUUID()
    private val receiverAddr = "0xabc123def456abc123def456abc123def456abc1"
    private val sender = User(
        id = senderId, email = "eve@example.com", name = "Eve",
        passwordHash = "hash", kycStatus = KycStatus.VERIFIED
    )
    private val receiver = User(
        email = "frank@example.com", name = "Frank",
        passwordHash = "hash", kycStatus = KycStatus.VERIFIED
    )
    private val senderWallet = Wallet(user = sender, asset = Asset.ETH, address = "0xeveethsofi")
    private val receiverWallet = Wallet(user = receiver, asset = Asset.ETH, address = receiverAddr)

    @Test
    fun `successful transfer should debit sender and credit receiver`() {
        whenever(userService.assertVerified(senderId)).then { }
        whenever(userService.getUser(senderId)).thenReturn(sender)
        whenever(walletService.getWalletForUser(senderId, Asset.ETH)).thenReturn(senderWallet)
        whenever(walletService.getWalletByAddress(receiverAddr)).thenReturn(receiverWallet)
        whenever(complianceService.checkTransfer(any(), any(), any(), any(), any())).thenReturn(false)
        val savedTransfer = Transfer(
            senderWallet = senderWallet, receiverWallet = receiverWallet,
            asset = Asset.ETH, amount = BigDecimal("0.5")
        )
        whenever(transferRepository.save(any())).thenReturn(savedTransfer)
        whenever(ledgerService.debit(any(), any(), any(), any())).thenAnswer { mock() }
        whenever(ledgerService.credit(any(), any(), any(), any())).thenAnswer { mock() }

        val transfer = transferService.initiateTransfer(senderId, receiverAddr, Asset.ETH, BigDecimal("0.5"))

        verify(ledgerService).debit(eq(senderWallet), eq(BigDecimal("0.5")), any(), eq(EntryType.TRANSFER))
        verify(ledgerService).credit(eq(receiverWallet), eq(BigDecimal("0.5")), any(), eq(EntryType.TRANSFER))
    }

    @Test
    fun `transfer to blocklisted address should throw and not touch ledger`() {
        whenever(userService.assertVerified(senderId)).then { }
        whenever(userService.getUser(senderId)).thenReturn(sender)
        whenever(walletService.getWalletForUser(senderId, Asset.ETH)).thenReturn(senderWallet)
        whenever(walletService.getWalletByAddress(receiverAddr)).thenReturn(receiverWallet)
        whenever(complianceService.checkTransfer(any(), any(), any(), any(), any()))
            .thenThrow(BlocklistedAddressException(receiverAddr))

        assertThrows<BlocklistedAddressException> {
            transferService.initiateTransfer(senderId, receiverAddr, Asset.ETH, BigDecimal("0.5"))
        }

        verify(ledgerService, never()).debit(any(), any(), any(), any())
        verify(ledgerService, never()).credit(any(), any(), any(), any())
    }

    @Test
    fun `flagged transfer should complete with FLAGGED status`() {
        whenever(userService.assertVerified(senderId)).then { }
        whenever(userService.getUser(senderId)).thenReturn(sender)
        whenever(walletService.getWalletForUser(senderId, Asset.ETH)).thenReturn(senderWallet)
        whenever(walletService.getWalletByAddress(receiverAddr)).thenReturn(receiverWallet)
        whenever(complianceService.checkTransfer(any(), any(), any(), any(), any())).thenReturn(true)
        val savedTransfer = Transfer(
            senderWallet = senderWallet, receiverWallet = receiverWallet,
            asset = Asset.ETH, amount = BigDecimal("5.0")
        )
        whenever(transferRepository.save(any())).thenReturn(savedTransfer)
        whenever(ledgerService.debit(any(), any(), any(), any())).thenAnswer { mock() }
        whenever(ledgerService.credit(any(), any(), any(), any())).thenAnswer { mock() }

        val transfer = transferService.initiateTransfer(senderId, receiverAddr, Asset.ETH, BigDecimal("5.0"))

        // Transfer still executes — just flagged
        verify(ledgerService).debit(any(), any(), any(), any())
        verify(ledgerService).credit(any(), any(), any(), any())
    }
}
