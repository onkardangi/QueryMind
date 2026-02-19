package com.querymind.service

import com.querymind.exception.QueryExecutionException
import com.querymind.model.dto.ColumnMeta
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import javax.sql.DataSource

@Service
class QueryExecutionService {

    private val log = LoggerFactory.getLogger(javaClass)

    data class ExecutionResult(
        val columns: List<ColumnMeta>,
        val rows: List<List<Any?>>,
        val executionTimeMs: Int
    )

    fun execute(dataSource: DataSource, sql: String): ExecutionResult {
        val startTime = System.currentTimeMillis()

        try {
            dataSource.connection.use { conn ->
                conn.prepareStatement(sql).use { stmt ->
                    stmt.queryTimeout = 30 // 30 second timeout
                    stmt.executeQuery().use { rs ->
                        val meta = rs.metaData
                        val columnCount = meta.columnCount

                        val columns = (1..columnCount).map { i ->
                            ColumnMeta(
                                name = meta.getColumnLabel(i),
                                type = meta.getColumnTypeName(i)
                            )
                        }

                        val rows = mutableListOf<List<Any?>>()
                        while (rs.next() && rows.size < 500) {
                            val row = (1..columnCount).map { i -> rs.getObject(i) }
                            rows.add(row)
                        }

                        val executionTime = (System.currentTimeMillis() - startTime).toInt()
                        return ExecutionResult(columns, rows, executionTime)
                    }
                }
            }
        } catch (e: Exception) {
            log.error("Query execution failed: {}", e.message)
            throw QueryExecutionException("Query execution failed: ${e.message}", e)
        }
    }
}
