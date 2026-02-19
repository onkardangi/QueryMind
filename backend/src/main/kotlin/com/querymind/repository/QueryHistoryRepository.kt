package com.querymind.repository

import com.querymind.model.QueryHistory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface QueryHistoryRepository : JpaRepository<QueryHistory, UUID> {
    fun findByUserIdAndConnectionId(userId: UUID, connectionId: UUID, pageable: Pageable): Page<QueryHistory>
    fun findByUserId(userId: UUID, pageable: Pageable): Page<QueryHistory>
}
