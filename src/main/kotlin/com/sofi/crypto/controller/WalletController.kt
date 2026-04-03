package com.sofi.crypto.controller

import com.sofi.crypto.dto.response.WalletResponse
import com.sofi.crypto.service.WalletService
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1")
class WalletController(
    private val walletService: WalletService
) {

    @GetMapping("/users/{userId}/wallets")
    fun getWallets(@PathVariable userId: UUID): List<WalletResponse> =
        walletService.getWalletsByUser(userId).map { WalletResponse.from(it) }
}
