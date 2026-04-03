package com.sofi.crypto.dto.response

import com.sofi.crypto.entity.Asset
import com.sofi.crypto.service.WalletBalance
import java.math.BigDecimal
import java.util.UUID

data class WalletResponse(
    val id: UUID,
    val asset: Asset,
    val address: String,
    val balance: BigDecimal
) {
    companion object {
        fun from(wb: WalletBalance) = WalletResponse(
            id = wb.wallet.id,
            asset = wb.wallet.asset,
            address = wb.wallet.address,
            balance = wb.balance
        )
    }
}
