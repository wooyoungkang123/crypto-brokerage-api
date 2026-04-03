package com.sofi.crypto.controller

import com.sofi.crypto.dto.request.CreateUserRequest
import com.sofi.crypto.dto.request.UpdateKycRequest
import com.sofi.crypto.dto.response.UserResponse
import com.sofi.crypto.service.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/users")
class UserController(
    private val userService: UserService,
    private val passwordEncoder: BCryptPasswordEncoder
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createUser(@Valid @RequestBody request: CreateUserRequest): UserResponse {
        val user = userService.createUser(
            email = request.email,
            name = request.name,
            passwordHash = passwordEncoder.encode(request.password)
        )
        return UserResponse.from(user)
    }

    @GetMapping("/{id}")
    fun getUser(@PathVariable id: UUID): UserResponse =
        UserResponse.from(userService.getUser(id))

    @PatchMapping("/{id}/kyc")
    fun updateKyc(@PathVariable id: UUID, @Valid @RequestBody request: UpdateKycRequest): UserResponse =
        UserResponse.from(userService.updateKycStatus(id, request.status))
}
