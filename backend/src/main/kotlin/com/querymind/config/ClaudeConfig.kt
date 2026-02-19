package com.querymind.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient

@Configuration
class ClaudeConfig(
    @Value("\${claude.api.base-url}") private val baseUrl: String,
    @Value("\${claude.api.key}") private val apiKey: String
) {

    @Bean
    fun claudeWebClient(): WebClient {
        return WebClient.builder()
            .baseUrl(baseUrl)
            .defaultHeader("x-api-key", apiKey)
            .defaultHeader("anthropic-version", "2023-06-01")
            .defaultHeader("Content-Type", "application/json")
            .build()
    }
}
