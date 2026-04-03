package com.sofi.crypto.compliance

import com.sofi.crypto.entity.ComplianceEvent
import com.sofi.crypto.entity.ComplianceEventType
import com.sofi.crypto.entity.User
import com.sofi.crypto.exception.BlocklistedAddressException
import com.sofi.crypto.repository.BlocklistRepository
import com.sofi.crypto.repository.ComplianceEventRepository
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class BlocklistChecker(
    private val blocklistRepository: BlocklistRepository,
    private val complianceEventRepository: ComplianceEventRepository
) {

    fun check(user: User, address: String, referenceId: UUID) {
        if (blocklistRepository.existsByAddress(address)) {
            complianceEventRepository.save(
                ComplianceEvent(
                    user = user,
                    eventType = ComplianceEventType.BLOCKLIST_HIT,
                    referenceId = referenceId,
                    details = """{"address":"$address"}"""
                )
            )
            throw BlocklistedAddressException(address)
        }
    }
}
