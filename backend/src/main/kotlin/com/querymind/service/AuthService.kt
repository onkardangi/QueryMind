package com.querymind.service

import com.querymind.exception.InvalidCredentialsException
import com.querymind.exception.UserAlreadyExistsException
import com.querymind.model.User
import com.querymind.model.dto.AuthResponse
import com.querymind.model.dto.UserDTO
import com.querymind.repository.UserRepository
import com.querymind.security.JwtTokenProvider
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtTokenProvider: JwtTokenProvider
) {

    fun register(email: String, password: String, name: String): AuthResponse {
        if (userRepository.existsByEmail(email)) {
            throw UserAlreadyExistsException(email)
        }

        val user = userRepository.save(
            User(
                email = email,
                passwordHash = passwordEncoder.encode(password),
                name = name
            )
        )

        val token = jwtTokenProvider.generateToken(user.id, user.email)
        return AuthResponse(token, user.toDTO())
    }

    fun login(email: String, password: String): AuthResponse {
        val user = userRepository.findByEmail(email) ?: throw InvalidCredentialsException()

        if (!passwordEncoder.matches(password, user.passwordHash)) {
            throw InvalidCredentialsException()
        }

        val token = jwtTokenProvider.generateToken(user.id, user.email)
        return AuthResponse(token, user.toDTO())
    }

    fun getCurrentUser(userId: UUID): UserDTO {
        val user = userRepository.findById(userId)
            .orElseThrow { InvalidCredentialsException() }
        return user.toDTO(includeCreatedAt = true)
    }

    private fun User.toDTO(includeCreatedAt: Boolean = false) = UserDTO(
        id = id,
        email = email,
        name = name,
        createdAt = if (includeCreatedAt) createdAt else null
    )
}
