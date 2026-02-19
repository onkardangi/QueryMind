package com.querymind.model.dto

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import java.time.OffsetDateTime
import java.util.UUID

data class CreateConnectionRequest(
    @field:NotBlank
    val name: String,

    @field:NotBlank
    val host: String,

    @field:Min(1)
    @field:Max(65535)
    val port: Int = 5432,

    @field:NotBlank
    val databaseName: String,

    @field:NotBlank
    val username: String,

    @field:NotBlank
    val password: String,

    val sslEnabled: Boolean = false
)

data class ConnectionDTO(
    val id: UUID,
    val name: String,
    val host: String,
    val port: Int,
    val databaseName: String,
    val username: String,
    val sslEnabled: Boolean,
    val isActive: Boolean,
    val lastTestedAt: OffsetDateTime?,
    val lastTestSuccess: Boolean?,
    val lastTestLatencyMs: Int?,
    val createdAt: OffsetDateTime
)

data class TestConnectionResponse(
    val success: Boolean,
    val latencyMs: Int?,
    val error: String? = null
)
