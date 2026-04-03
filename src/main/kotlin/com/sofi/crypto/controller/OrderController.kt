package com.sofi.crypto.controller

import com.sofi.crypto.dto.request.PlaceOrderRequest
import com.sofi.crypto.dto.response.OrderResponse
import com.sofi.crypto.service.OrderService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1")
class OrderController(
    private val orderService: OrderService
) {

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    fun placeOrder(
        @Valid @RequestBody request: PlaceOrderRequest,
        @RequestHeader(value = "Idempotency-Key", required = false) idempotencyKey: String?
    ): OrderResponse {
        val order = orderService.placeOrder(
            userId = UUID.fromString(request.userId),
            asset = request.asset,
            side = request.side,
            quantity = request.quantity,
            idempotencyKey = idempotencyKey
        )
        return OrderResponse.from(order)
    }

    @GetMapping("/orders/{id}")
    fun getOrder(@PathVariable id: UUID): OrderResponse =
        OrderResponse.from(orderService.getOrder(id))

    @GetMapping("/users/{userId}/orders")
    fun getOrdersForUser(@PathVariable userId: UUID): List<OrderResponse> =
        orderService.getOrdersForUser(userId).map { OrderResponse.from(it) }
}
