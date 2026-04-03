package com.sofi.crypto.service

import com.sofi.crypto.entity.EntryType
import com.sofi.crypto.entity.LedgerEntry
import com.sofi.crypto.entity.Wallet
import com.sofi.crypto.exception.InsufficientFundsException
import com.sofi.crypto.repository.LedgerRepository
import jakarta.persistence.EntityManager
import jakarta.persistence.LockModeType
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.util.UUID

@Service
class LedgerService(
    private val ledgerRepository: LedgerRepository,
    private val entityManager: EntityManager
) {

    fun getBalance(wallet: Wallet): BigDecimal =
        ledgerRepository.getCurrentBalance(wallet.id)

    @Transactional
    fun debit(wallet: Wallet, amount: BigDecimal, referenceId: UUID, entryType: EntryType): LedgerEntry {
        require(amount > BigDecimal.ZERO) { "Debit amount must be positive" }

        // Lock the wallet row to prevent concurrent balance reads
        entityManager.lock(wallet, LockModeType.PESSIMISTIC_WRITE)

        val currentBalance = getBalance(wallet)
        if (currentBalance < amount) {
            throw InsufficientFundsException(wallet.asset.name)
        }

        val balanceAfter = currentBalance - amount
        val entry = LedgerEntry(
            wallet = wallet,
            amount = amount.negate(),
            balanceAfter = balanceAfter,
            entryType = entryType,
            referenceId = referenceId
        )
        return ledgerRepository.save(entry)
    }

    @Transactional
    fun credit(wallet: Wallet, amount: BigDecimal, referenceId: UUID, entryType: EntryType): LedgerEntry {
        require(amount > BigDecimal.ZERO) { "Credit amount must be positive" }

        entityManager.lock(wallet, LockModeType.PESSIMISTIC_WRITE)

        val currentBalance = getBalance(wallet)
        val balanceAfter = currentBalance + amount
        val entry = LedgerEntry(
            wallet = wallet,
            amount = amount,
            balanceAfter = balanceAfter,
            entryType = entryType,
            referenceId = referenceId
        )
        return ledgerRepository.save(entry)
    }
}
