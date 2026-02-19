package com.querymind.service

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test

class SchemaServiceTest {

    companion object {
        private const val JDBC_URL = "jdbc:postgresql://localhost:5433/querymind"
        private const val USERNAME = "querymind"
        private const val PASSWORD = "querymind_local"

        private var dbAvailable = false

        @JvmStatic
        @BeforeAll
        fun checkDb() {
            dbAvailable = try {
                createDataSource().use { ds ->
                    ds.connection.use { conn ->
                        conn.prepareStatement("SELECT 1").use { it.execute() }
                        // Set up test tables
                        conn.prepareStatement(
                            """
                            CREATE TABLE IF NOT EXISTS users (
                                id SERIAL PRIMARY KEY,
                                name VARCHAR(255) NOT NULL,
                                email VARCHAR(255) UNIQUE NOT NULL,
                                created_at TIMESTAMP DEFAULT NOW()
                            )
                            """.trimIndent()
                        ).use { it.execute() }
                        conn.prepareStatement(
                            """
                            CREATE TABLE IF NOT EXISTS orders (
                                id SERIAL PRIMARY KEY,
                                user_id INTEGER NOT NULL REFERENCES users(id),
                                total NUMERIC(10, 2) NOT NULL,
                                created_at TIMESTAMP DEFAULT NOW()
                            )
                            """.trimIndent()
                        ).use { it.execute() }
                        conn.prepareStatement(
                            "INSERT INTO users (name, email) VALUES ('Alice', 'alice@test.com') ON CONFLICT DO NOTHING"
                        ).use { it.execute() }
                        conn.prepareStatement(
                            """
                            INSERT INTO orders (user_id, total)
                            SELECT u.id, 99.99 FROM users u WHERE u.email = 'alice@test.com'
                            AND NOT EXISTS (SELECT 1 FROM orders)
                            """.trimIndent()
                        ).use { it.execute() }
                    }
                }
                true
            } catch (e: Exception) {
                System.err.println("Test DB not available at $JDBC_URL: ${e.message}")
                false
            }
        }

        private fun createDataSource(): HikariDataSource {
            val config = HikariConfig().apply {
                jdbcUrl = JDBC_URL
                username = USERNAME
                password = PASSWORD
                maximumPoolSize = 2
            }
            return HikariDataSource(config)
        }
    }

    private val service = SchemaService()

    @Test
    fun `getSchema returns tables with columns`() {
        assumeTrue(dbAvailable, "Test DB not available — start docker-compose first")
        createDataSource().use { ds ->
            val schema = service.getSchema(ds)
            assertTrue(schema.isNotEmpty())

            val usersTable = schema.find { t -> t.tableName == "users" }
            assertNotNull(usersTable)
            assertTrue(usersTable!!.columns.isNotEmpty())

            val idCol = usersTable.columns.find { c -> c.name == "id" }
            assertNotNull(idCol)
            assertTrue(idCol!!.isPrimaryKey)
        }
    }

    @Test
    fun `getSchema detects foreign keys`() {
        assumeTrue(dbAvailable, "Test DB not available — start docker-compose first")
        createDataSource().use { ds ->
            val schema = service.getSchema(ds)
            val ordersTable = schema.find { t -> t.tableName == "orders" }
            assertNotNull(ordersTable)

            val userIdCol = ordersTable!!.columns.find { c -> c.name == "user_id" }
            assertNotNull(userIdCol)
            assertTrue(userIdCol!!.isForeignKey)
            assertEquals("users", userIdCol.referencesTable)
        }
    }

    @Test
    fun `formatForPrompt produces compact output`() {
        val tables = listOf(
            SchemaService.TableSchema(
                tableName = "orders",
                columns = listOf(
                    SchemaService.ColumnInfo("id", "uuid", false, true, false, null, null, emptyList()),
                    SchemaService.ColumnInfo("user_id", "uuid", false, false, true, "users", "id", emptyList()),
                    SchemaService.ColumnInfo("total", "numeric", false, false, false, null, null, listOf("99.99"))
                ),
                estimatedRowCount = 15000
            )
        )

        val result = service.formatForPrompt(tables, "show me orders")
        assertTrue(result.contains("TABLE orders"))
        assertTrue(result.contains("PK"))
        assertTrue(result.contains("FK->users.id"))
        assertTrue(result.contains("~15000 rows"))
    }

    @Test
    fun `formatForPrompt limits to 40 tables with relevance scoring`() {
        val tables = (1..60).map { i ->
            SchemaService.TableSchema(
                tableName = "table_$i",
                columns = listOf(
                    SchemaService.ColumnInfo("id", "integer", false, true, false, null, null, emptyList())
                ),
                estimatedRowCount = 100
            )
        }

        val result = service.formatForPrompt(tables, "find table_1 data")
        val lines = result.trim().split("\n")
        assertEquals(40, lines.size)
        assertTrue(lines[0].contains("table_1"))
    }
}
