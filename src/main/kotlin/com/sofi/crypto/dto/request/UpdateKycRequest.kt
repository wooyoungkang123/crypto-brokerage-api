package com.sofi.crypto.dto.request

import com.sofi.crypto.entity.KycStatus
import jakarta.validation.constraints.NotNull

data class UpdateKycRequest(
    @field:NotNull
    val status: KycStatus
)
