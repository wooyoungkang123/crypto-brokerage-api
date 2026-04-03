package com.sofi.crypto.dto.request

import com.sofi.crypto.entity.Asset
import com.sofi.crypto.entity.OrderSide
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.NotNull
import java.math.BigDecimal

data class PlaceOrderRequest(
    @field:NotNull
    val userId: String,

    @field:NotNull
    val asset: Asset,

    @field:NotNull
    val side: OrderSide,

    @field:NotNull
    @field:DecimalMin(value = "0.00000001", message = "Quantity must be greater than 0")
    val quantity: BigDecimal
)
