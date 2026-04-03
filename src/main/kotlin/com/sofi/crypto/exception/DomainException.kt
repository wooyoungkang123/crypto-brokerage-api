package com.sofi.crypto.exception

sealed class DomainException(val code: String, message: String) : RuntimeException(message)

class KycNotVerifiedException(userId: String) :
    DomainException("KYC_NOT_VERIFIED", "User $userId is not KYC verified")

class InsufficientFundsException(asset: String) :
    DomainException("INSUFFICIENT_FUNDS", "Insufficient $asset balance")

class VelocityLimitExceededException(limitUsd: String) :
    DomainException("VELOCITY_LIMIT_EXCEEDED", "24-hour transfer limit of \$$limitUsd exceeded")

class BlocklistedAddressException(address: String) :
    DomainException("BLOCKLIST_HIT", "Address $address is on the blocklist")

class InvalidAddressException(address: String) :
    DomainException("INVALID_ADDRESS", "Address format is invalid: $address")

class UserNotFoundException(id: String) :
    DomainException("USER_NOT_FOUND", "User not found: $id")

class WalletNotFoundException(detail: String) :
    DomainException("WALLET_NOT_FOUND", "Wallet not found: $detail")

class OrderNotFoundException(id: String) :
    DomainException("ORDER_NOT_FOUND", "Order not found: $id")

class TransferNotFoundException(id: String) :
    DomainException("TRANSFER_NOT_FOUND", "Transfer not found: $id")

class DuplicateEmailException(email: String) :
    DomainException("DUPLICATE_EMAIL", "Email already registered: $email")

class UnsupportedAssetException(asset: String) :
    DomainException("UNSUPPORTED_ASSET", "Asset not supported: $asset")
