package com.sofi.crypto.service

import com.sofi.crypto.compliance.ComplianceService
import com.sofi.crypto.entity.*
import com.sofi.crypto.exception.TransferNotFoundException
import com.sofi.crypto.repository.TransferRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.util.UUID

@Service
class TransferService(
    private val userService: UserService,
    private val walletService: WalletService,
    private val ledgerService: LedgerService,
    private val complianceService: ComplianceService,
    private val auditLogService: AuditLogService,
    private val transferRepository: TransferRepository
) {

    fun getTransfer(transferId: UUID): Transfer =
        transferRepository.findById(transferId).orElseThrow { TransferNotFoundException(transferId.toString()) }

    @Transactional
    fun initiateTransfer(
        senderUserId: UUID,
        destinationAddress: String,
        asset: Asset,
        amount: BigDecimal,
        idempotencyKey: String? = null
    ): Transfer {
        // Idempotency
        if (idempotencyKey != null) {
            transferRepository.findByIdempotencyKey(idempotencyKey)?.let { return it }
        }

        userService.assertVerified(senderUserId)
        val sender = userService.getUser(senderUserId)
        val senderWallet = walletService.getWalletForUser(senderUserId, asset)
        val receiverWallet = walletService.getWalletByAddress(destinationAddress)

        // Full compliance gauntlet: address validation, blocklist, velocity, flagging
        val shouldFlag = complianceService.checkTransfer(
            sender = sender,
            destinationAddress = destinationAddress,
            asset = asset,
            amount = amount,
            transferId = UUID.randomUUID() // placeholder until saved
        )

        val transfer = transferRepository.save(
            Transfer(
                senderWallet = senderWallet,
                receiverWallet = receiverWallet,
                asset = asset,
                amount = amount,
                idempotencyKey = idempotencyKey
            )
        )

        try {
            ledgerService.debit(senderWallet, amount, transfer.id, EntryType.TRANSFER)
            ledgerService.credit(receiverWallet, amount, transfer.id, EntryType.TRANSFER)

            transfer.status = if (shouldFlag) TransferStatus.FLAGGED else TransferStatus.COMPLETED
            auditLogService.log(
                "TRANSFER", transfer.id, transfer.status.name, senderUserId,
                mapOf("asset" to asset, "amount" to amount, "to" to destinationAddress, "flagged" to shouldFlag)
            )

        } catch (ex: Exception) {
            transfer.status = TransferStatus.FAILED
            transfer.failureReason = ex.message
            throw ex
        } finally {
            transferRepository.save(transfer)
        }

        return transfer
    }
}
