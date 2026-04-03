package com.sofi.crypto.dto.request

import com.sofi.crypto.entity.Asset
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal

data class TransferRequest(
    @field:NotNull
    val senderUserId: String,

    @field:NotBlank
    val destinationAddress: String,

    @field:NotNull
    val asset: Asset,

    @field:NotNull
    @field:DecimalMin(value = "0.00000001", message = "Amount must be greater than 0")
    val amount: BigDecimal
)
