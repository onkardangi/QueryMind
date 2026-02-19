package com.querymind.repository

import com.querymind.model.DatabaseConnection
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ConnectionRepository : JpaRepository<DatabaseConnection, UUID> {
    fun findByUserId(userId: UUID): List<DatabaseConnection>
    fun findByIdAndUserId(id: UUID, userId: UUID): DatabaseConnection?
}
