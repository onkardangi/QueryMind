package com.querymind.controller

import com.querymind.model.QueryHistory
import com.querymind.model.dto.QueryHistoryDTO
import com.querymind.model.dto.QueryRequest
import com.querymind.model.dto.QueryResponse
import com.querymind.repository.QueryHistoryRepository
import com.querymind.service.*
import jakarta.validation.Valid
import kotlinx.coroutines.runBlocking
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/queries")
class QueryController(
    private val connectionService: ConnectionService,
    private val schemaService: SchemaService,
    private val claudeService: ClaudeService,
    private val sqlValidationService: SqlValidationService,
    private val queryExecutionService: QueryExecutionService,
    private val visualizationService: VisualizationService,
    private val queryHistoryRepository: QueryHistoryRepository
) {

    private val log = LoggerFactory.getLogger(javaClass)

    @PostMapping
    fun query(@Valid @RequestBody request: QueryRequest): QueryResponse = runBlocking {
        val userId = currentUserId()
        val dataSource = connectionService.getDataSource(request.connectionId, userId)

        // Step 1: Get schema
        val schema = schemaService.getSchema(dataSource)
        val schemaPrompt = schemaService.formatForPrompt(schema, request.naturalLanguageQuery)

        // Step 2: Generate SQL via Claude
        val generatedSql = claudeService.generateSql(schemaPrompt, request.naturalLanguageQuery)

        // Step 3: Validate SQL
        val validation = sqlValidationService.validate(generatedSql)

        if (!validation.isValid) {
            val history = queryHistoryRepository.save(
                QueryHistory(
                    userId = userId,
                    connectionId = request.connectionId,
                    naturalLanguageQuery = request.naturalLanguageQuery,
                    generatedSql = generatedSql,
                    executionStatus = "BLOCKED"
                )
            )
            return@runBlocking QueryResponse(
                id = history.id,
                naturalLanguageQuery = request.naturalLanguageQuery,
                generatedSql = generatedSql,
                executionStatus = "BLOCKED",
                rowCount = null,
                executionTimeMs = null,
                columns = emptyList(),
                rows = emptyList(),
                aiExplanation = null,
                chartType = null,
                blockedReason = validation.blockedReason,
                errorMessage = null,
                createdAt = history.createdAt
            )
        }

        val safeSql = validation.sanitizedQuery!!

        // Step 4: Execute query
        try {
            val result = queryExecutionService.execute(dataSource, safeSql)

            // Step 5: Infer chart type
            val chartType = visualizationService.inferChartType(result.columns, result.rows, result.rows.size)

            // Step 6: Get AI explanation
            val preview = result.rows.take(5).joinToString("\n") { row ->
                row.joinToString(" | ") { it?.toString() ?: "NULL" }
            }
            val explanation = try {
                claudeService.explainResults(
                    request.naturalLanguageQuery,
                    safeSql,
                    preview,
                    result.rows.size
                )
            } catch (e: Exception) {
                log.warn("Failed to get AI explanation: {}", e.message)
                null
            }

            val history = queryHistoryRepository.save(
                QueryHistory(
                    userId = userId,
                    connectionId = request.connectionId,
                    naturalLanguageQuery = request.naturalLanguageQuery,
                    generatedSql = safeSql,
                    executionStatus = "SUCCESS",
                    rowCount = result.rows.size,
                    executionTimeMs = result.executionTimeMs,
                    aiExplanation = explanation,
                    chartType = chartType.name
                )
            )

            QueryResponse(
                id = history.id,
                naturalLanguageQuery = request.naturalLanguageQuery,
                generatedSql = safeSql,
                executionStatus = "SUCCESS",
                rowCount = result.rows.size,
                executionTimeMs = result.executionTimeMs,
                columns = result.columns,
                rows = result.rows,
                aiExplanation = explanation,
                chartType = chartType.name,
                blockedReason = null,
                errorMessage = null,
                createdAt = history.createdAt
            )
        } catch (e: Exception) {
            val history = queryHistoryRepository.save(
                QueryHistory(
                    userId = userId,
                    connectionId = request.connectionId,
                    naturalLanguageQuery = request.naturalLanguageQuery,
                    generatedSql = safeSql,
                    executionStatus = "FAILED",
                    errorMessage = e.message
                )
            )

            QueryResponse(
                id = history.id,
                naturalLanguageQuery = request.naturalLanguageQuery,
                generatedSql = safeSql,
                executionStatus = "FAILED",
                rowCount = null,
                executionTimeMs = null,
                columns = emptyList(),
                rows = emptyList(),
                aiExplanation = null,
                chartType = null,
                blockedReason = null,
                errorMessage = e.message,
                createdAt = history.createdAt
            )
        }
    }

    @GetMapping
    fun history(
        @RequestParam(required = false) connectionId: UUID?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int
    ): Page<QueryHistoryDTO> {
        val userId = currentUserId()
        val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))

        val historyPage = if (connectionId != null) {
            queryHistoryRepository.findByUserIdAndConnectionId(userId, connectionId, pageable)
        } else {
            queryHistoryRepository.findByUserId(userId, pageable)
        }

        return historyPage.map { it.toDTO() }
    }

    private fun currentUserId(): UUID =
        SecurityContextHolder.getContext().authentication.principal as UUID

    private fun QueryHistory.toDTO() = QueryHistoryDTO(
        id = id,
        naturalLanguageQuery = naturalLanguageQuery,
        generatedSql = generatedSql,
        executionStatus = executionStatus,
        rowCount = rowCount,
        executionTimeMs = executionTimeMs,
        chartType = chartType,
        createdAt = createdAt
    )
}
