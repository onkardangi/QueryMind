package com.querymind.service

import com.querymind.exception.ConnectionNotFoundException
import com.querymind.exception.ConnectionTestFailedException
import com.querymind.model.DatabaseConnection
import com.querymind.model.dto.ConnectionDTO
import com.querymind.model.dto.CreateConnectionRequest
import com.querymind.model.dto.TestConnectionResponse
import com.querymind.repository.ConnectionRepository
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import java.time.OffsetDateTime
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

@Service
class ConnectionService(
    private val connectionRepository: ConnectionRepository,
    @Value("\${encryption.key}") private val encryptionKey: String
) {

    private val log = LoggerFactory.getLogger(javaClass)
    private val poolRegistry = ConcurrentHashMap<UUID, HikariDataSource>()

    fun getConnections(userId: UUID): List<ConnectionDTO> {
        return connectionRepository.findByUserId(userId).map { it.toDTO() }
    }

    fun createConnection(userId: UUID, request: CreateConnectionRequest): ConnectionDTO {
        val connection = connectionRepository.save(
            DatabaseConnection(
                userId = userId,
                name = request.name,
                host = request.host,
                port = request.port,
                databaseName = request.databaseName,
                dbUsername = request.username,
                encryptedPassword = encrypt(request.password),
                sslEnabled = request.sslEnabled
            )
        )
        return connection.toDTO()
    }

    fun testConnection(connectionId: UUID, userId: UUID): TestConnectionResponse {
        val connection = connectionRepository.findByIdAndUserId(connectionId, userId)
            ?: throw ConnectionNotFoundException(connectionId.toString())

        val startTime = System.currentTimeMillis()
        return try {
            val ds = getOrCreatePool(connection)
            ds.connection.use { conn ->
                conn.prepareStatement("SELECT 1").use { it.execute() }
            }
            val latency = (System.currentTimeMillis() - startTime).toInt()

            connection.lastTestedAt = OffsetDateTime.now()
            connection.lastTestSuccess = true
            connection.lastTestLatencyMs = latency
            connectionRepository.save(connection)

            TestConnectionResponse(success = true, latencyMs = latency)
        } catch (e: Exception) {
            connection.lastTestedAt = OffsetDateTime.now()
            connection.lastTestSuccess = false
            connectionRepository.save(connection)

            TestConnectionResponse(success = false, latencyMs = null, error = e.message)
        }
    }

    fun deleteConnection(connectionId: UUID, userId: UUID) {
        val connection = connectionRepository.findByIdAndUserId(connectionId, userId)
            ?: throw ConnectionNotFoundException(connectionId.toString())

        // Close and evict pool
        poolRegistry.remove(connectionId)?.close()
        connectionRepository.delete(connection)
    }

    fun getDataSource(connectionId: UUID, userId: UUID): HikariDataSource {
        val connection = connectionRepository.findByIdAndUserId(connectionId, userId)
            ?: throw ConnectionNotFoundException(connectionId.toString())
        return getOrCreatePool(connection)
    }

    private fun getOrCreatePool(connection: DatabaseConnection): HikariDataSource {
        return poolRegistry.computeIfAbsent(connection.id) {
            val password = decrypt(connection.encryptedPassword)
            val sslParam = if (connection.sslEnabled) "&sslmode=require" else ""
            val config = HikariConfig().apply {
                jdbcUrl = "jdbc:postgresql://${connection.host}:${connection.port}/${connection.databaseName}?ApplicationName=QueryMind$sslParam"
                username = connection.dbUsername
                this.password = password
                maximumPoolSize = 3
                connectionTimeout = 5000
                isReadOnly = true
                minimumIdle = 1
                poolName = "qm-user-${connection.id}"
            }
            HikariDataSource(config)
        }
    }

    @Scheduled(fixedDelay = 1800000) // 30 minutes
    fun cleanupIdlePools() {
        val activeConnectionIds = connectionRepository.findAll()
            .filter { it.isActive }
            .map { it.id }
            .toSet()

        poolRegistry.keys.forEach { id ->
            if (id !in activeConnectionIds) {
                log.info("Closing idle pool for connection {}", id)
                poolRegistry.remove(id)?.close()
            }
        }
    }

    private fun encrypt(plaintext: String): String {
        val key = SecretKeySpec(hexToBytes(encryptionKey), "AES")
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = cipher.iv
        val encrypted = cipher.doFinal(plaintext.toByteArray())
        // Prepend IV to ciphertext
        val combined = iv + encrypted
        return bytesToHex(combined)
    }

    private fun decrypt(ciphertext: String): String {
        val combined = hexToBytes(ciphertext)
        val iv = combined.copyOfRange(0, 12) // GCM IV is 12 bytes
        val encrypted = combined.copyOfRange(12, combined.size)
        val key = SecretKeySpec(hexToBytes(encryptionKey), "AES")
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        return String(cipher.doFinal(encrypted))
    }

    private fun hexToBytes(hex: String): ByteArray {
        return hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }

    private fun bytesToHex(bytes: ByteArray): String {
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun DatabaseConnection.toDTO() = ConnectionDTO(
        id = id,
        name = name,
        host = host,
        port = port,
        databaseName = databaseName,
        username = dbUsername,
        sslEnabled = sslEnabled,
        isActive = isActive,
        lastTestedAt = lastTestedAt,
        lastTestSuccess = lastTestSuccess,
        lastTestLatencyMs = lastTestLatencyMs,
        createdAt = createdAt
    )
}
