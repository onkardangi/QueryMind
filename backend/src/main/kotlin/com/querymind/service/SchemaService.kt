package com.querymind.service

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import javax.sql.DataSource

@Service
class SchemaService {

    private val log = LoggerFactory.getLogger(javaClass)

    data class ColumnInfo(
        val name: String,
        val dataType: String,
        val isNullable: Boolean,
        val isPrimaryKey: Boolean,
        val isForeignKey: Boolean,
        val referencesTable: String?,
        val referencesColumn: String?,
        val sampleValues: List<String>
    )

    data class TableSchema(
        val tableName: String,
        val columns: List<ColumnInfo>,
        val estimatedRowCount: Long
    )

    fun getSchema(dataSource: DataSource): List<TableSchema> {
        dataSource.connection.use { conn ->
            val tables = mutableListOf<String>()

            // Get all user tables
            conn.prepareStatement(
                """
                SELECT table_name FROM information_schema.tables
                WHERE table_schema = 'public' AND table_type = 'BASE TABLE'
                ORDER BY table_name
                """.trimIndent()
            ).use { stmt ->
                stmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        tables.add(rs.getString("table_name"))
                    }
                }
            }

            // Get primary keys
            val primaryKeys = mutableMapOf<String, MutableSet<String>>()
            conn.prepareStatement(
                """
                SELECT tc.table_name, kcu.column_name
                FROM information_schema.table_constraints tc
                JOIN information_schema.key_column_usage kcu
                    ON tc.constraint_name = kcu.constraint_name
                    AND tc.table_schema = kcu.table_schema
                WHERE tc.constraint_type = 'PRIMARY KEY'
                    AND tc.table_schema = 'public'
                """.trimIndent()
            ).use { stmt ->
                stmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        primaryKeys
                            .getOrPut(rs.getString("table_name")) { mutableSetOf() }
                            .add(rs.getString("column_name"))
                    }
                }
            }

            // Get foreign keys
            data class FkInfo(val referencesTable: String, val referencesColumn: String)
            val foreignKeys = mutableMapOf<String, MutableMap<String, FkInfo>>()
            conn.prepareStatement(
                """
                SELECT
                    kcu.table_name,
                    kcu.column_name,
                    ccu.table_name AS references_table,
                    ccu.column_name AS references_column
                FROM information_schema.table_constraints tc
                JOIN information_schema.key_column_usage kcu
                    ON tc.constraint_name = kcu.constraint_name
                    AND tc.table_schema = kcu.table_schema
                JOIN information_schema.constraint_column_usage ccu
                    ON tc.constraint_name = ccu.constraint_name
                    AND tc.table_schema = ccu.table_schema
                WHERE tc.constraint_type = 'FOREIGN KEY'
                    AND tc.table_schema = 'public'
                """.trimIndent()
            ).use { stmt ->
                stmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        foreignKeys
                            .getOrPut(rs.getString("table_name")) { mutableMapOf() }[rs.getString("column_name")] =
                            FkInfo(rs.getString("references_table"), rs.getString("references_column"))
                    }
                }
            }

            // Get estimated row counts
            val rowCounts = mutableMapOf<String, Long>()
            conn.prepareStatement(
                """
                SELECT relname, reltuples::BIGINT AS estimate
                FROM pg_class
                WHERE relname = ANY(?)
                """.trimIndent()
            ).use { stmt ->
                stmt.setArray(1, conn.createArrayOf("TEXT", tables.toTypedArray()))
                stmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        rowCounts[rs.getString("relname")] = maxOf(0, rs.getLong("estimate"))
                    }
                }
            }

            // Build table schemas with columns
            return tables.map { tableName ->
                val columns = mutableListOf<ColumnInfo>()

                conn.prepareStatement(
                    """
                    SELECT column_name, data_type, is_nullable
                    FROM information_schema.columns
                    WHERE table_schema = 'public' AND table_name = ?
                    ORDER BY ordinal_position
                    """.trimIndent()
                ).use { stmt ->
                    stmt.setString(1, tableName)
                    stmt.executeQuery().use { rs ->
                        while (rs.next()) {
                            val colName = rs.getString("column_name")
                            val fk = foreignKeys[tableName]?.get(colName)

                            // Sample values
                            val samples = mutableListOf<String>()
                            try {
                                conn.prepareStatement(
                                    "SELECT DISTINCT \"$colName\" FROM \"$tableName\" WHERE \"$colName\" IS NOT NULL LIMIT 3"
                                ).use { sampleStmt ->
                                    sampleStmt.executeQuery().use { sampleRs ->
                                        while (sampleRs.next()) {
                                            samples.add(sampleRs.getString(1) ?: "NULL")
                                        }
                                    }
                                }
                            } catch (e: Exception) {
                                log.debug("Could not get samples for {}.{}: {}", tableName, colName, e.message)
                            }

                            columns.add(
                                ColumnInfo(
                                    name = colName,
                                    dataType = rs.getString("data_type"),
                                    isNullable = rs.getString("is_nullable") == "YES",
                                    isPrimaryKey = primaryKeys[tableName]?.contains(colName) == true,
                                    isForeignKey = fk != null,
                                    referencesTable = fk?.referencesTable,
                                    referencesColumn = fk?.referencesColumn,
                                    sampleValues = samples
                                )
                            )
                        }
                    }
                }

                TableSchema(
                    tableName = tableName,
                    columns = columns,
                    estimatedRowCount = rowCounts[tableName] ?: 0
                )
            }
        }
    }

    fun formatForPrompt(tables: List<TableSchema>, userQuery: String): String {
        val relevantTables = if (tables.size > 40) {
            val queryWords = userQuery.lowercase().split(Regex("""\s+""")).toSet()
            tables.sortedByDescending { table ->
                val tableWords = (listOf(table.tableName) + table.columns.map { it.name })
                    .flatMap { it.lowercase().split("_") }
                    .toSet()
                tableWords.intersect(queryWords).size
            }.take(40)
        } else {
            tables
        }

        return relevantTables.joinToString("\n") { table ->
            val cols = table.columns.joinToString(", ") { col ->
                buildString {
                    append(col.name)
                    append(" ")
                    append(col.dataType.uppercase())
                    if (col.isPrimaryKey) append(" PK")
                    if (col.isForeignKey) append(" FK->${col.referencesTable}.${col.referencesColumn}")
                }
            }
            "TABLE ${table.tableName} ($cols) ~${table.estimatedRowCount} rows"
        }
    }
}
