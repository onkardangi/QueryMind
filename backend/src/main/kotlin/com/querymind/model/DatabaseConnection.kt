package com.querymind.model

import jakarta.persistence.*
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "database_connections")
class DatabaseConnection(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @Column(name = "user_id", nullable = false)
    val userId: UUID,

    @Column(nullable = false)
    var name: String,

    @Column(nullable = false)
    var host: String,

    @Column(nullable = false)
    var port: Int = 5432,

    @Column(name = "database_name", nullable = false)
    var databaseName: String,

    @Column(name = "db_username", nullable = false)
    var dbUsername: String,

    @Column(name = "encrypted_password", nullable = false)
    var encryptedPassword: String,

    @Column(name = "ssl_enabled", nullable = false)
    var sslEnabled: Boolean = false,

    @Column(name = "is_active", nullable = false)
    var isActive: Boolean = true,

    @Column(name = "last_tested_at")
    var lastTestedAt: OffsetDateTime? = null,

    @Column(name = "last_test_success")
    var lastTestSuccess: Boolean? = null,

    @Column(name = "last_test_latency_ms")
    var lastTestLatencyMs: Int? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now()
)
