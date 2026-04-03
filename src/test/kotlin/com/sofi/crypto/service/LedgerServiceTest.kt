package com.sofi.crypto.service

import com.sofi.crypto.entity.*
import com.sofi.crypto.exception.InsufficientFundsException
import com.sofi.crypto.repository.LedgerRepository
import jakarta.persistence.EntityManager
import jakarta.persistence.LockModeType
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.*
import java.math.BigDecimal
import java.util.UUID

class LedgerServiceTest {

    private val ledgerRepository = mock<LedgerRepository>()
    private val entityManager = mock<EntityManager>()

    private val ledgerService = LedgerService(ledgerRepository, entityManager)

    private val user = User(
        email = "carol@example.com", name = "Carol",
        passwordHash = "hash", kycStatus = KycStatus.VERIFIED
    )
    private val wallet = Wallet(user = user, asset = Asset.USDC, address = "0xtest123usdcsofi")

    @Test
    fun `debit should succeed when balance is sufficient`() {
        whenever(ledgerRepository.getCurrentBalance(wallet.id)).thenReturn(BigDecimal("1000.00"))
        whenever(ledgerRepository.save(any<com.sofi.crypto.entity.LedgerEntry>())).thenAnswer { it.arguments[0] }

        ledgerService.debit(wallet, BigDecimal("500.00"), UUID.randomUUID(), EntryType.TRADE)

        verify(ledgerRepository).save(argThat { balanceAfter == BigDecimal("500.00") && amount == BigDecimal("-500.00") })
    }

    @Test
    fun `debit should throw InsufficientFundsException when balance is too low`() {
        whenever(ledgerRepository.getCurrentBalance(wallet.id)).thenReturn(BigDecimal("100.00"))

        assertThrows<InsufficientFundsException> {
            ledgerService.debit(wallet, BigDecimal("500.00"), UUID.randomUUID(), EntryType.TRADE)
        }

        verify(ledgerRepository, never()).save(any())
    }

    @Test
    fun `credit should increase balance`() {
        whenever(ledgerRepository.getCurrentBalance(wallet.id)).thenReturn(BigDecimal("200.00"))
        whenever(ledgerRepository.save(any<com.sofi.crypto.entity.LedgerEntry>())).thenAnswer { it.arguments[0] }

        ledgerService.credit(wallet, BigDecimal("300.00"), UUID.randomUUID(), EntryType.DEPOSIT)

        verify(ledgerRepository).save(argThat { balanceAfter == BigDecimal("500.00") && amount == BigDecimal("300.00") })
    }

    @Test
    fun `debit with zero balance should throw InsufficientFundsException`() {
        whenever(ledgerRepository.getCurrentBalance(wallet.id)).thenReturn(BigDecimal.ZERO)

        assertThrows<InsufficientFundsException> {
            ledgerService.debit(wallet, BigDecimal("0.001"), UUID.randomUUID(), EntryType.TRADE)
        }
    }
}
