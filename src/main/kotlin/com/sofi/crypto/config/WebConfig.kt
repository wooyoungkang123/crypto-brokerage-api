package com.sofi.crypto.config

import org.springframework.boot.web.servlet.FilterRegistrationBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.web.filter.ShallowEtagHeaderFilter
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import org.springframework.web.util.ContentCachingResponseWrapper
import jakarta.servlet.Filter
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletRequest
import jakarta.servlet.ServletResponse
import jakarta.servlet.http.HttpServletResponse

@Configuration
class WebConfig(
    private val idempotencyInterceptor: IdempotencyInterceptor
) : WebMvcConfigurer {

    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(idempotencyInterceptor)
            .addPathPatterns("/api/v1/**")
    }

    @Bean
    fun passwordEncoder(): BCryptPasswordEncoder = BCryptPasswordEncoder()

    // Wrap responses so the idempotency interceptor can read the body after commit
    @Bean
    fun responseWrapperFilter(): FilterRegistrationBean<Filter> {
        val filter = FilterRegistrationBean(Filter { request, response, chain ->
            val wrapped = ContentCachingResponseWrapper(response as HttpServletResponse)
            chain.doFilter(request, wrapped)
            wrapped.copyBodyToResponse()
        })
        filter.addUrlPatterns("/api/v1/*")
        filter.order = 1
        return filter
    }
}
