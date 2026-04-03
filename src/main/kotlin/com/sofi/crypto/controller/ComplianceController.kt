package com.sofi.crypto.controller

import com.sofi.crypto.compliance.ComplianceService
import com.sofi.crypto.dto.response.ComplianceEventResponse
import com.sofi.crypto.service.PriceFeedService
import com.sofi.crypto.entity.Asset
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

@RestController
@RequestMapping("/api/v1")
class ComplianceController(
    private val complianceService: ComplianceService,
    private val priceFeedService: PriceFeedService
) {

    @GetMapping("/compliance/events")
    fun getAllEvents(): List<ComplianceEventResponse> =
        complianceService.getAllEvents().map { ComplianceEventResponse.from(it) }

    @GetMapping("/prices")
    fun getPrices(): Map<Asset, BigDecimal> = priceFeedService.getAllPrices()
}
