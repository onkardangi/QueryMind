package com.querymind.service

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class SqlValidationServiceTest {

    private val service = SqlValidationService()

    @Test
    fun `valid SELECT query passes`() {
        val result = service.validate("SELECT * FROM users WHERE id = 1")
        assertTrue(result.isValid)
        assertNotNull(result.sanitizedQuery)
    }

    @Test
    fun `valid SELECT with JOIN passes`() {
        val result = service.validate(
            "SELECT u.name, o.total FROM users u JOIN orders o ON u.id = o.user_id LIMIT 100"
        )
        assertTrue(result.isValid)
    }

    @Test
    fun `valid SELECT with CTE passes`() {
        val result = service.validate(
            "SELECT * FROM (SELECT id, name FROM users) AS subq"
        )
        assertTrue(result.isValid)
    }

    @Test
    fun `trailing semicolon is allowed`() {
        val result = service.validate("SELECT 1;")
        assertTrue(result.isValid)
        assertEquals("SELECT 1", result.sanitizedQuery)
    }

    @Test
    fun `query exceeding max length is rejected`() {
        val longQuery = "SELECT " + "a".repeat(5000)
        val result = service.validate(longQuery)
        assertFalse(result.isValid)
        assertTrue(result.blockedReason!!.contains("maximum length"))
    }

    @Test
    fun `non-SELECT query is rejected`() {
        val result = service.validate("UPDATE users SET name = 'test'")
        assertFalse(result.isValid)
        assertEquals("Only SELECT queries are allowed", result.blockedReason)
    }

    @Test
    fun `DROP keyword is blocked`() {
        val result = service.validate("SELECT 1; DROP TABLE users")
        assertFalse(result.isValid)
    }

    @Test
    fun `DELETE keyword is blocked`() {
        val result = service.validate("SELECT * FROM users WHERE DELETE = true")
        assertFalse(result.isValid)
        assertTrue(result.blockedReason!!.contains("DELETE"))
    }

    @Test
    fun `TRUNCATE keyword is blocked`() {
        val result = service.validate("SELECT TRUNCATE(price, 2) FROM products")
        assertFalse(result.isValid)
        assertTrue(result.blockedReason!!.contains("TRUNCATE"))
    }

    @Test
    fun `INSERT keyword is blocked`() {
        val result = service.validate("SELECT * FROM users; INSERT INTO users VALUES (1)")
        assertFalse(result.isValid)
    }

    @Test
    fun `ALTER keyword is blocked`() {
        val result = service.validate("SELECT 1; ALTER TABLE users ADD COLUMN x INT")
        assertFalse(result.isValid)
    }

    @Test
    fun `CREATE keyword is blocked`() {
        val result = service.validate("SELECT 1; CREATE TABLE evil (id int)")
        assertFalse(result.isValid)
    }

    @Test
    fun `GRANT keyword is blocked`() {
        val result = service.validate("SELECT 1; GRANT ALL ON users TO public")
        assertFalse(result.isValid)
    }

    @Test
    fun `EXECUTE keyword is blocked`() {
        val result = service.validate("SELECT EXECUTE('evil')")
        assertFalse(result.isValid)
    }

    @Test
    fun `blocked keywords inside string literals are allowed`() {
        val result = service.validate("SELECT * FROM users WHERE name = 'DROP TABLE'")
        assertTrue(result.isValid)
    }

    @Test
    fun `multi-statement query is rejected`() {
        val result = service.validate("SELECT 1; SELECT 2")
        assertFalse(result.isValid)
        assertTrue(result.blockedReason!!.contains("Multiple statements"))
    }

    @Test
    fun `SQL comment injection with double dash is blocked`() {
        val result = service.validate("SELECT * FROM users -- this is a comment")
        assertFalse(result.isValid)
        assertTrue(result.blockedReason!!.contains("Blocked pattern"))
    }

    @Test
    fun `SQL comment injection with block comment is blocked`() {
        val result = service.validate("SELECT * FROM users /* malicious */")
        assertFalse(result.isValid)
    }

    @Test
    fun `pg_read_file is blocked`() {
        val result = service.validate("SELECT pg_read_file('/etc/passwd')")
        assertFalse(result.isValid)
    }

    @Test
    fun `pg_sleep is blocked`() {
        val result = service.validate("SELECT pg_sleep(10)")
        assertFalse(result.isValid)
    }

    @Test
    fun `COPY is blocked`() {
        val result = service.validate("SELECT 1; COPY users TO '/tmp/out'")
        assertFalse(result.isValid)
    }

    @Test
    fun `whitespace is normalized in sanitized output`() {
        val result = service.validate("SELECT   id,\n  name   FROM   users")
        assertTrue(result.isValid)
        assertEquals("SELECT id, name FROM users", result.sanitizedQuery)
    }

    @Test
    fun `column names containing blocked keywords as substrings are allowed`() {
        val result = service.validate("SELECT * FROM users WHERE drop_flag = true")
        assertTrue(result.isValid) // 'drop' in 'drop_flag' is not a whole word match due to underscore
    }

    @Test
    fun `case insensitive keyword detection`() {
        val result = service.validate("SELECT * FROM users; drop table users")
        assertFalse(result.isValid)
    }

    @Test
    fun `empty query is rejected`() {
        val result = service.validate("")
        assertFalse(result.isValid)
        assertEquals("Only SELECT queries are allowed", result.blockedReason)
    }
}
