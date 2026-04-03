package com.sofi.crypto.repository

import com.sofi.crypto.entity.Blocklist
import org.springframework.data.jpa.repository.JpaRepository

interface BlocklistRepository : JpaRepository<Blocklist, String> {
    fun existsByAddress(address: String): Boolean
}
