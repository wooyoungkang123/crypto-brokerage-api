package com.sofi.crypto.controller

import com.sofi.crypto.dto.request.TransferRequest
import com.sofi.crypto.dto.response.TransferResponse
import com.sofi.crypto.service.TransferService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/transfers")
class TransferController(
    private val transferService: TransferService
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun initiateTransfer(
        @Valid @RequestBody request: TransferRequest,
        @RequestHeader(value = "Idempotency-Key", required = false) idempotencyKey: String?
    ): TransferResponse {
        val transfer = transferService.initiateTransfer(
            senderUserId = UUID.fromString(request.senderUserId),
            destinationAddress = request.destinationAddress,
            asset = request.asset,
            amount = request.amount,
            idempotencyKey = idempotencyKey
        )
        return TransferResponse.from(transfer)
    }

    @GetMapping("/{id}")
    fun getTransfer(@PathVariable id: UUID): TransferResponse =
        TransferResponse.from(transferService.getTransfer(id))
}
