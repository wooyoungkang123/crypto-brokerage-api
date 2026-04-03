package com.sofi.crypto.compliance

import com.sofi.crypto.entity.Asset
import com.sofi.crypto.entity.ComplianceEvent
import com.sofi.crypto.entity.ComplianceEventType
import com.sofi.crypto.entity.User
import com.sofi.crypto.repository.ComplianceEventRepository
import com.sofi.crypto.service.PriceFeedService
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.util.UUID

@Component
class FlaggingRule(
    private val complianceEventRepository: ComplianceEventRepository,
    private val priceFeedService: PriceFeedService
) {

    companion object {
        val FLAGGING_THRESHOLD_USD = BigDecimal("3000.00")
    }

    /**
     * Returns true if the transfer should be flagged (amount >= $3,000 USD equivalent).
     * Also persists a compliance event. The transfer still proceeds but is marked FLAGGED.
     */
    fun shouldFlag(user: User, asset: Asset, amount: BigDecimal, referenceId: UUID): Boolean {
        val priceUsd = priceFeedService.getPrice(asset)
        val usdEquivalent = amount * priceUsd

        if (usdEquivalent >= FLAGGING_THRESHOLD_USD) {
            complianceEventRepository.save(
                ComplianceEvent(
                    user = user,
                    eventType = ComplianceEventType.LARGE_TRANSFER_FLAGGED,
                    referenceId = referenceId,
                    details = """{"asset":"$asset","amount":"$amount","usdEquivalent":"$usdEquivalent","threshold":"$FLAGGING_THRESHOLD_USD"}"""
                )
            )
            return true
        }
        return false
    }
}
