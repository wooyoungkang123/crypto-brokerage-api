package com.sofi.crypto.repository

import com.sofi.crypto.entity.LedgerEntry
import com.sofi.crypto.entity.Wallet
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

interface LedgerRepository : JpaRepository<LedgerEntry, UUID> {

    // Get current balance: the balance_after of the most recent entry for a wallet
    @Query(
        value = """
            SELECT COALESCE(
                (SELECT balance_after FROM ledger_entries
                 WHERE wallet_id = :walletId
                 ORDER BY created_at DESC, id DESC
                 LIMIT 1),
                0
            )
        """,
        nativeQuery = true
    )
    fun getCurrentBalance(@Param("walletId") walletId: UUID): BigDecimal

    // Sum of debits (negative amounts) for a user's wallets in the past window, converted to USD
    // Used for velocity checking
    @Query(
        value = """
            SELECT COALESCE(SUM(ABS(le.amount) * :usdRate), 0)
            FROM ledger_entries le
            JOIN wallets w ON le.wallet_id = w.id
            WHERE w.user_id = :userId
              AND le.amount < 0
              AND le.created_at >= :since
        """,
        nativeQuery = true
    )
    fun sumDebitsInUsdSince(
        @Param("userId") userId: UUID,
        @Param("since") since: Instant,
        @Param("usdRate") usdRate: BigDecimal
    ): BigDecimal

    fun findTopByWalletOrderByCreatedAtDescIdDesc(wallet: Wallet): LedgerEntry?
}
