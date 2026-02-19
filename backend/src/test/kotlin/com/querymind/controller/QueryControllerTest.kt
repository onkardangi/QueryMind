package com.querymind.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.querymind.model.dto.ColumnMeta
import com.querymind.model.dto.QueryRequest
import com.querymind.repository.QueryHistoryRepository
import com.querymind.service.*
import com.zaxxer.hikari.HikariDataSource
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.http.MediaType
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import java.util.UUID

class QueryControllerTest {

    private lateinit var mockMvc: MockMvc
    private val objectMapper: ObjectMapper = jacksonObjectMapper().findAndRegisterModules()

    private val connectionService: ConnectionService = mock()
    private val schemaService: SchemaService = mock()
    private val claudeService: ClaudeService = mock()
    private val sqlValidationService: SqlValidationService = mock()
    private val queryExecutionService: QueryExecutionService = mock()
    private val visualizationService: VisualizationService = mock()
    private val queryHistoryRepository: QueryHistoryRepository = mock()

    @BeforeEach
    fun setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(
            QueryController(
                connectionService, schemaService, claudeService,
                sqlValidationService, queryExecutionService,
                visualizationService, queryHistoryRepository
            )
        ).build()
    }

    private fun setAuth(userId: UUID) {
        SecurityContextHolder.getContext().authentication =
            UsernamePasswordAuthenticationToken(userId, null, emptyList())
    }

    @Test
    fun `POST query returns SUCCESS with valid query`() {
        val connectionId = UUID.randomUUID()
        val userId = UUID.randomUUID()
        setAuth(userId)
        val mockDataSource = mock<HikariDataSource>()

        whenever(connectionService.getDataSource(eq(connectionId), any())).thenReturn(mockDataSource)
        whenever(schemaService.getSchema(any())).thenReturn(emptyList())
        whenever(schemaService.formatForPrompt(any(), any())).thenReturn("TABLE users (id INT PK)")
        runBlocking {
            whenever(claudeService.generateSql(any(), any())).thenReturn("SELECT * FROM users")
        }
        whenever(sqlValidationService.validate(any())).thenReturn(
            SqlValidationService.ValidationResult(true, sanitizedQuery = "SELECT * FROM users")
        )
        whenever(queryExecutionService.execute(any(), any())).thenReturn(
            QueryExecutionService.ExecutionResult(
                columns = listOf(ColumnMeta("id", "int4"), ColumnMeta("name", "varchar")),
                rows = listOf(listOf(1, "Alice")),
                executionTimeMs = 15
            )
        )
        whenever(visualizationService.inferChartType(any(), any(), any()))
            .thenReturn(VisualizationService.ChartType.TABLE)
        runBlocking {
            whenever(claudeService.explainResults(any(), any(), any(), any())).thenReturn("Found 1 user.")
        }
        whenever(queryHistoryRepository.save(any())).thenAnswer { it.arguments[0] }

        mockMvc.post("/api/queries") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(
                QueryRequest(connectionId, "show all users")
            )
        }.andExpect {
            status { isOk() }
        }
    }

    @Test
    fun `POST query returns BLOCKED when SQL is invalid`() {
        val connectionId = UUID.randomUUID()
        val userId = UUID.randomUUID()
        setAuth(userId)
        val mockDataSource = mock<HikariDataSource>()

        whenever(connectionService.getDataSource(eq(connectionId), any())).thenReturn(mockDataSource)
        whenever(schemaService.getSchema(any())).thenReturn(emptyList())
        whenever(schemaService.formatForPrompt(any(), any())).thenReturn("TABLE users (id INT PK)")
        runBlocking {
            whenever(claudeService.generateSql(any(), any())).thenReturn("DROP TABLE users")
        }
        whenever(sqlValidationService.validate(any())).thenReturn(
            SqlValidationService.ValidationResult(false, blockedReason = "Blocked keyword: DROP")
        )
        whenever(queryHistoryRepository.save(any())).thenAnswer { it.arguments[0] }

        mockMvc.post("/api/queries") {
            contentType = MediaType.APPLICATION_JSON
            content = objectMapper.writeValueAsString(
                QueryRequest(connectionId, "delete everything")
            )
        }.andExpect {
            status { isOk() }
        }
    }
}
