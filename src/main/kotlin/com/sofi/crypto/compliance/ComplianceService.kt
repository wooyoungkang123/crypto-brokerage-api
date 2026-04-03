package com.sofi.crypto.compliance

import com.sofi.crypto.entity.Asset
import com.sofi.crypto.entity.ComplianceEvent
import com.sofi.crypto.entity.User
import com.sofi.crypto.exception.InvalidAddressException
import com.sofi.crypto.repository.ComplianceEventRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.util.UUID

@Service
class ComplianceService(
    private val velocityChecker: VelocityChecker,
    private val blocklistChecker: BlocklistChecker,
    private val flaggingRule: FlaggingRule,
    private val complianceEventRepository: ComplianceEventRepository
) {

    companion object {
        // Bitcoin: starts with 1, 3, or bc1; ETH/USDC: starts with 0x + 40 hex chars
        private val BTC_ADDRESS_REGEX = Regex("^[13][a-km-zA-HJ-NP-Z1-9]{25,34}$|^bc1[a-z0-9]{6,87}$")
        private val ETH_ADDRESS_REGEX = Regex("^0x[0-9a-fA-F]{1,42}$")
    }

    /**
     * Full compliance check for an outgoing transfer.
     * @return true if transfer should be flagged (large amount), false if clean
     */
    fun checkTransfer(
        sender: User,
        destinationAddress: String,
        asset: Asset,
        amount: BigDecimal,
        transferId: UUID
    ): Boolean {
        validateAddress(asset, destinationAddress)
        blocklistChecker.check(sender, destinationAddress, transferId)
        velocityChecker.check(sender, asset, amount, transferId)
        return flaggingRule.shouldFlag(sender, asset, amount, transferId)
    }

    /**
     * Velocity check only — used for orders (no address involved).
     */
    fun checkOrder(user: User, asset: Asset, amount: BigDecimal, orderId: UUID) {
        velocityChecker.check(user, asset, amount, orderId)
    }

    fun getAllEvents(): List<ComplianceEvent> =
        complianceEventRepository.findAllByOrderByCreatedAtDesc()

    fun getEventsForUser(user: User): List<ComplianceEvent> =
        complianceEventRepository.findAllByUserOrderByCreatedAtDesc(user)

    private fun validateAddress(asset: Asset, address: String) {
        val valid = when (asset) {
            com.sofi.crypto.entity.Asset.BTC -> BTC_ADDRESS_REGEX.matches(address)
            com.sofi.crypto.entity.Asset.ETH,
            com.sofi.crypto.entity.Asset.USDC -> ETH_ADDRESS_REGEX.matches(address)
        }
        if (!valid) throw InvalidAddressException(address)
    }
}
