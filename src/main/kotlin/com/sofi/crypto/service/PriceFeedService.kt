package com.sofi.crypto.service

import com.sofi.crypto.entity.Asset
import com.sofi.crypto.exception.UnsupportedAssetException
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

@Service
class PriceFeedService {

    private val prices = ConcurrentHashMap<Asset, BigDecimal>().apply {
        put(Asset.BTC, BigDecimal("65000.00"))
        put(Asset.ETH, BigDecimal("3200.00"))
        put(Asset.USDC, BigDecimal("1.00"))
    }

    fun getPrice(asset: Asset): BigDecimal =
        prices[asset] ?: throw UnsupportedAssetException(asset.name)

    fun getAllPrices(): Map<Asset, BigDecimal> = prices.toMap()

    // Simulate realistic price drift every 30 seconds (±2%)
    @Scheduled(fixedDelay = 30_000)
    fun refreshPrices() {
        for (asset in listOf(Asset.BTC, Asset.ETH)) {
            val current = prices[asset] ?: continue
            val drift = BigDecimal(1.0 + (Random.nextDouble() - 0.5) * 0.04)
            prices[asset] = (current * drift).setScale(2, RoundingMode.HALF_UP)
        }
        // USDC is always pegged at $1
        prices[Asset.USDC] = BigDecimal.ONE
    }
}
