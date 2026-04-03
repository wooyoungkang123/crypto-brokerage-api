package com.sofi.crypto.repository

import com.sofi.crypto.entity.ComplianceEvent
import com.sofi.crypto.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ComplianceEventRepository : JpaRepository<ComplianceEvent, UUID> {
    fun findAllByUserOrderByCreatedAtDesc(user: User): List<ComplianceEvent>
    fun findAllByOrderByCreatedAtDesc(): List<ComplianceEvent>
}
