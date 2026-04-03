package com.sofi.crypto.compliance

import com.sofi.crypto.entity.Asset
import com.sofi.crypto.entity.ComplianceEvent
import com.sofi.crypto.entity.ComplianceEventType
import com.sofi.crypto.entity.User
import com.sofi.crypto.exception.VelocityLimitExceededException
import com.sofi.crypto.repository.ComplianceEventRepository
import com.sofi.crypto.repository.LedgerRepository
import com.sofi.crypto.service.PriceFeedService
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@Component
class VelocityChecker(
    private val ledgerRepository: LedgerRepository,
    private val complianceEventRepository: ComplianceEventRepository,
    private val priceFeedService: PriceFeedService
) {

    companion object {
        val DAILY_LIMIT_USD = BigDecimal("10000.00")
        val WINDOW_HOURS = 24L
    }

    /**
     * Checks whether adding [additionalUsd] would breach the 24-hour velocity limit.
     * Throws [VelocityLimitExceededException] and logs a compliance event if it would.
     */
    fun check(user: User, asset: Asset, amount: BigDecimal, referenceId: UUID) {
        val since = Instant.now().minus(WINDOW_HOURS, ChronoUnit.HOURS)
        val priceUsd = priceFeedService.getPrice(asset)
        val additionalUsd = amount * priceUsd

        val rollingUsd = ledgerRepository.sumDebitsInUsdSince(user.id, since, priceUsd)
        val projectedUsd = rollingUsd + additionalUsd

        if (projectedUsd > DAILY_LIMIT_USD) {
            complianceEventRepository.save(
                ComplianceEvent(
                    user = user,
                    eventType = ComplianceEventType.VELOCITY_LIMIT_EXCEEDED,
                    referenceId = referenceId,
                    details = """{"rollingUsd":"$rollingUsd","additionalUsd":"$additionalUsd","limitUsd":"$DAILY_LIMIT_USD"}"""
                )
            )
            throw VelocityLimitExceededException(DAILY_LIMIT_USD.toPlainString())
        }
    }
}
