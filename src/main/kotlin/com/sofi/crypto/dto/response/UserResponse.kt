package com.sofi.crypto.dto.response

import com.sofi.crypto.entity.KycStatus
import com.sofi.crypto.entity.User
import java.time.Instant
import java.util.UUID

data class UserResponse(
    val id: UUID,
    val email: String,
    val name: String,
    val kycStatus: KycStatus,
    val createdAt: Instant
) {
    companion object {
        fun from(user: User) = UserResponse(
            id = user.id,
            email = user.email,
            name = user.name,
            kycStatus = user.kycStatus,
            createdAt = user.createdAt
        )
    }
}
