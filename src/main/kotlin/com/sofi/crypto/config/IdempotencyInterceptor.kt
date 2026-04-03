package com.sofi.crypto.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.sofi.crypto.entity.IdempotencyKey
import com.sofi.crypto.repository.IdempotencyKeyRepository
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor
import org.springframework.web.util.ContentCachingResponseWrapper

@Component
class IdempotencyInterceptor(
    private val idempotencyKeyRepository: IdempotencyKeyRepository,
    private val objectMapper: ObjectMapper
) : HandlerInterceptor {

    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        if (request.method != "POST") return true

        val key = request.getHeader("Idempotency-Key") ?: return true

        idempotencyKeyRepository.findById(key).ifPresent { cached ->
            response.status = cached.statusCode
            response.contentType = "application/json"
            response.writer.write(cached.responseBody)
            response.writer.flush()
            // Signal that the response has been written — stop further processing
            request.setAttribute("idempotency_short_circuit", true)
        }

        return !request.getAttribute("idempotency_short_circuit").let { it == true }
    }

    override fun afterCompletion(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any,
        ex: Exception?
    ) {
        if (request.method != "POST" || ex != null) return

        val key = request.getHeader("Idempotency-Key") ?: return
        if (idempotencyKeyRepository.existsById(key)) return

        val wrapper = response as? ContentCachingResponseWrapper ?: return
        val body = String(wrapper.contentAsByteArray, Charsets.UTF_8)
        if (body.isBlank()) return

        idempotencyKeyRepository.save(
            IdempotencyKey(
                key = key,
                responseBody = body,
                statusCode = response.status
            )
        )
    }
}
