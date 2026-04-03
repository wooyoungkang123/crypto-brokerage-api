package com.sofi.crypto.dto.response

import com.sofi.crypto.entity.*
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

data class TransferResponse(
    val id: UUID,
    val senderWalletId: UUID,
    val receiverWalletId: UUID,
    val asset: Asset,
    val amount: BigDecimal,
    val status: TransferStatus,
    val failureReason: String?,
    val createdAt: Instant
) {
    companion object {
        fun from(transfer: Transfer) = TransferResponse(
            id = transfer.id,
            senderWalletId = transfer.senderWallet.id,
            receiverWalletId = transfer.receiverWallet.id,
            asset = transfer.asset,
            amount = transfer.amount,
            status = transfer.status,
            failureReason = transfer.failureReason,
            createdAt = transfer.createdAt
        )
    }
}
