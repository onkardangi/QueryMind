package com.querymind.service

import org.springframework.stereotype.Service

@Service
class SqlValidationService {

    companion object {
        private val BLOCKED_KEYWORDS = setOf(
            "DROP", "DELETE", "TRUNCATE", "UPDATE", "INSERT", "ALTER",
            "CREATE", "REPLACE", "MERGE", "UPSERT", "GRANT", "REVOKE",
            "EXEC", "EXECUTE", "CALL"
        )

        private val BLOCKED_PATTERNS = listOf(
            Regex("""--"""),
            Regex("""/\*"""),
            Regex("""\bpg_read_file\b""", RegexOption.IGNORE_CASE),
            Regex("""\bpg_ls_dir\b""", RegexOption.IGNORE_CASE),
            Regex("""\bCOPY\b""", RegexOption.IGNORE_CASE),
            Regex("""\bpg_sleep\b""", RegexOption.IGNORE_CASE)
        )

        private const val MAX_QUERY_LENGTH = 5000
    }

    data class ValidationResult(
        val isValid: Boolean,
        val blockedReason: String? = null,
        val sanitizedQuery: String? = null
    )

    fun validate(sql: String): ValidationResult {
        // 1. Length check
        if (sql.length > MAX_QUERY_LENGTH) {
            return ValidationResult(false, blockedReason = "Query exceeds maximum length of $MAX_QUERY_LENGTH characters")
        }

        val trimmed = sql.trim()

        // 2. Must start with SELECT
        if (!trimmed.uppercase().startsWith("SELECT")) {
            return ValidationResult(false, blockedReason = "Only SELECT queries are allowed")
        }

        // 3. Strip string literals before checking keywords to avoid false positives
        val withoutStrings = removeStringLiterals(trimmed)

        // 4. Check for blocked keywords as whole words (case-insensitive)
        for (keyword in BLOCKED_KEYWORDS) {
            val pattern = Regex("""\b${keyword}\b""", RegexOption.IGNORE_CASE)
            if (pattern.containsMatchIn(withoutStrings)) {
                return ValidationResult(false, blockedReason = "Blocked keyword detected: $keyword")
            }
        }

        // 5. Check blocked regex patterns
        for (pattern in BLOCKED_PATTERNS) {
            if (pattern.containsMatchIn(withoutStrings)) {
                return ValidationResult(false, blockedReason = "Blocked pattern detected: ${pattern.pattern}")
            }
        }

        // 6. No multiple statements — reject semicolons except trailing
        val withoutTrailingSemicolon = trimmed.trimEnd().removeSuffix(";").trim()
        if (withoutTrailingSemicolon.contains(";")) {
            return ValidationResult(false, blockedReason = "Multiple statements are not allowed")
        }

        // Valid — return sanitized query with normalized whitespace
        val sanitized = trimmed.removeSuffix(";").trim().replace(Regex("""\s+"""), " ")
        return ValidationResult(true, sanitizedQuery = sanitized)
    }

    private fun removeStringLiterals(sql: String): String {
        // Remove single-quoted string literals (handling escaped quotes)
        return sql.replace(Regex("""'(?:[^'\\]|\\.)*'"""), "''")
    }
}
