package com.querymind.model.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.OffsetDateTime
import java.util.UUID

data class QueryRequest(
    @field:NotNull
    val connectionId: UUID,

    @field:NotBlank
    val naturalLanguageQuery: String
)

data class ColumnMeta(
    val name: String,
    val type: String
)

data class QueryResponse(
    val id: UUID,
    val naturalLanguageQuery: String,
    val generatedSql: String,
    val executionStatus: String,
    val rowCount: Int?,
    val executionTimeMs: Int?,
    val columns: List<ColumnMeta>,
    val rows: List<List<Any?>>,
    val aiExplanation: String?,
    val chartType: String?,
    val blockedReason: String?,
    val errorMessage: String?,
    val createdAt: OffsetDateTime
)

data class QueryHistoryDTO(
    val id: UUID,
    val naturalLanguageQuery: String,
    val generatedSql: String,
    val executionStatus: String,
    val rowCount: Int?,
    val executionTimeMs: Int?,
    val chartType: String?,
    val createdAt: OffsetDateTime
)
