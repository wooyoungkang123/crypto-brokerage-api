package com.sofi.crypto.service

import com.sofi.crypto.entity.Asset
import com.sofi.crypto.entity.Wallet
import com.sofi.crypto.exception.WalletNotFoundException
import com.sofi.crypto.repository.LedgerRepository
import com.sofi.crypto.repository.WalletRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.util.UUID

data class WalletBalance(val wallet: Wallet, val balance: BigDecimal)

@Service
class WalletService(
    private val walletRepository: WalletRepository,
    private val ledgerRepository: LedgerRepository,
    private val userService: UserService
) {

    fun getWalletsByUser(userId: UUID): List<WalletBalance> {
        val user = userService.getUser(userId)
        return walletRepository.findAllByUser(user).map { wallet ->
            WalletBalance(wallet, ledgerRepository.getCurrentBalance(wallet.id))
        }
    }

    fun getWallet(walletId: UUID): Wallet =
        walletRepository.findById(walletId).orElseThrow { WalletNotFoundException(walletId.toString()) }

    fun getWalletForUser(userId: UUID, asset: Asset): Wallet {
        val user = userService.getUser(userId)
        return walletRepository.findByUserAndAsset(user, asset)
            ?: throw WalletNotFoundException("user=$userId asset=$asset")
    }

    fun getWalletByAddress(address: String): Wallet =
        walletRepository.findByAddress(address)
            ?: throw WalletNotFoundException("address=$address")
}
