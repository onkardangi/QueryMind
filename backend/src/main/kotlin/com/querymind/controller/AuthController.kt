package com.querymind.controller

import com.querymind.model.dto.AuthResponse
import com.querymind.model.dto.LoginRequest
import com.querymind.model.dto.RegisterRequest
import com.querymind.model.dto.UserDTO
import com.querymind.service.AuthService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/auth")
class AuthController(private val authService: AuthService) {

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody request: RegisterRequest): AuthResponse {
        return authService.register(request.email, request.password, request.name)
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): AuthResponse {
        return authService.login(request.email, request.password)
    }

    @GetMapping("/me")
    fun me(): UserDTO {
        val userId = SecurityContextHolder.getContext().authentication.principal as UUID
        return authService.getCurrentUser(userId)
    }
}
