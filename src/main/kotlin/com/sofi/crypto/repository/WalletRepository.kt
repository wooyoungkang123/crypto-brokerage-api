package com.sofi.crypto.repository

import com.sofi.crypto.entity.Asset
import com.sofi.crypto.entity.User
import com.sofi.crypto.entity.Wallet
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface WalletRepository : JpaRepository<Wallet, UUID> {
    fun findByUserAndAsset(user: User, asset: Asset): Wallet?
    fun findAllByUser(user: User): List<Wallet>
    fun findByAddress(address: String): Wallet?
}
