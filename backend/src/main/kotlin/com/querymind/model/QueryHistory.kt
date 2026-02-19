package com.querymind.model

import jakarta.persistence.*
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "query_history")
class QueryHistory(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @Column(name = "user_id", nullable = false)
    val userId: UUID,

    @Column(name = "connection_id", nullable = false)
    val connectionId: UUID,

    @Column(name = "natural_language_query", nullable = false, columnDefinition = "TEXT")
    val naturalLanguageQuery: String,

    @Column(name = "generated_sql", nullable = false, columnDefinition = "TEXT")
    val generatedSql: String,

    @Column(name = "sql_was_modified", nullable = false)
    val sqlWasModified: Boolean = false,

    @Column(name = "execution_status", nullable = false)
    val executionStatus: String,

    @Column(name = "row_count")
    val rowCount: Int? = null,

    @Column(name = "execution_time_ms")
    val executionTimeMs: Int? = null,

    @Column(name = "error_message", columnDefinition = "TEXT")
    val errorMessage: String? = null,

    @Column(name = "ai_explanation", columnDefinition = "TEXT")
    val aiExplanation: String? = null,

    @Column(name = "chart_type")
    val chartType: String? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now()
)
