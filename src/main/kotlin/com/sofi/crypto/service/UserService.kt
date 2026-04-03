package com.sofi.crypto.service

import com.sofi.crypto.entity.Asset
import com.sofi.crypto.entity.KycStatus
import com.sofi.crypto.entity.User
import com.sofi.crypto.entity.Wallet
import com.sofi.crypto.exception.DuplicateEmailException
import com.sofi.crypto.exception.KycNotVerifiedException
import com.sofi.crypto.exception.UserNotFoundException
import com.sofi.crypto.repository.UserRepository
import com.sofi.crypto.repository.WalletRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class UserService(
    private val userRepository: UserRepository,
    private val walletRepository: WalletRepository
) {

    fun getUser(id: UUID): User =
        userRepository.findById(id).orElseThrow { UserNotFoundException(id.toString()) }

    @Transactional
    fun createUser(email: String, name: String, passwordHash: String): User {
        if (userRepository.existsByEmail(email)) {
            throw DuplicateEmailException(email)
        }
        val user = userRepository.save(User(email = email, name = name, passwordHash = passwordHash))

        // Auto-provision wallets for all supported assets
        for (asset in Asset.entries) {
            walletRepository.save(
                Wallet(
                    user = user,
                    asset = asset,
                    address = generateAddress(asset, user.id)
                )
            )
        }

        return user
    }

    @Transactional
    fun updateKycStatus(id: UUID, status: KycStatus): User {
        val user = getUser(id)
        user.kycStatus = status
        return userRepository.save(user)
    }

    fun assertVerified(userId: UUID) {
        val user = getUser(userId)
        if (user.kycStatus != KycStatus.VERIFIED) {
            throw KycNotVerifiedException(userId.toString())
        }
    }

    private fun generateAddress(asset: Asset, userId: UUID): String {
        val prefix = when (asset) {
            Asset.BTC -> "1"
            Asset.ETH -> "0x"
            Asset.USDC -> "0x"
        }
        // Deterministic address for demo: prefix + first 8 chars of userId + asset
        val shortId = userId.toString().replace("-", "").take(8)
        return "$prefix${shortId}${asset.name.lowercase()}sofi"
    }
}
