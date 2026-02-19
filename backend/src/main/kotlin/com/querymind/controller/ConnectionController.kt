package com.querymind.controller

import com.querymind.model.dto.ConnectionDTO
import com.querymind.model.dto.CreateConnectionRequest
import com.querymind.model.dto.TestConnectionResponse
import com.querymind.service.ConnectionService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/connections")
class ConnectionController(private val connectionService: ConnectionService) {

    @GetMapping
    fun list(): List<ConnectionDTO> {
        return connectionService.getConnections(currentUserId())
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: CreateConnectionRequest): ConnectionDTO {
        return connectionService.createConnection(currentUserId(), request)
    }

    @PostMapping("/{id}/test")
    fun test(@PathVariable id: UUID): TestConnectionResponse {
        return connectionService.testConnection(id, currentUserId())
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: UUID) {
        connectionService.deleteConnection(id, currentUserId())
    }

    private fun currentUserId(): UUID =
        SecurityContextHolder.getContext().authentication.principal as UUID
}
