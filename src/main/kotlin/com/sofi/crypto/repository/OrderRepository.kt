package com.sofi.crypto.repository

import com.sofi.crypto.entity.Order
import com.sofi.crypto.entity.User
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface OrderRepository : JpaRepository<Order, UUID> {
    fun findAllByUserOrderByCreatedAtDesc(user: User): List<Order>
    fun findByIdempotencyKey(idempotencyKey: String): Order?
}
