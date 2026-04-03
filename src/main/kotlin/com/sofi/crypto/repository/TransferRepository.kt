package com.sofi.crypto.repository

import com.sofi.crypto.entity.Transfer
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface TransferRepository : JpaRepository<Transfer, UUID> {
    fun findByIdempotencyKey(idempotencyKey: String): Transfer?
}
