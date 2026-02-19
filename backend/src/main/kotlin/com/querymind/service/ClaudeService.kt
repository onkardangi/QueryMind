package com.querymind.service

import com.querymind.exception.ClaudeApiException
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import org.springframework.web.reactive.function.client.awaitBody

@Service
class ClaudeService(
    private val claudeWebClient: WebClient,
    @Value("\${claude.api.model}") private val model: String,
    @Value("\${claude.api.max-tokens}") private val maxTokens: Int
) {

    private val log = LoggerFactory.getLogger(javaClass)

    suspend fun generateSql(schema: String, userQuery: String): String {
        val systemPrompt = """
            You are an expert PostgreSQL analyst. Generate a single, safe SELECT query
            based on the user's question and the database schema provided.

            Rules:
            - Return ONLY the SQL query — no explanation, no markdown, no backticks
            - Only use SELECT statements
            - Use proper PostgreSQL syntax and functions
            - Use meaningful column aliases for clarity
            - Add LIMIT 500 if the query could return unbounded rows
            - Use CTEs for complex queries to improve readability

            Database Schema:
            $schema
        """.trimIndent()

        return callClaude(systemPrompt, userQuery)
    }

    suspend fun explainResults(
        nlQuery: String,
        sql: String,
        resultPreview: String,
        rowCount: Int
    ): String {
        val systemPrompt = """
            You are a helpful data analyst. Given the user's original question, the SQL
            that ran, and a preview of the results, write a clear 2-3 sentence explanation
            of what the data shows. Be specific — include actual numbers, trends, or
            notable findings. Avoid restating the question.

            Question: $nlQuery
            SQL: $sql
            Result preview (first 5 rows): $resultPreview
            Total rows returned: $rowCount
        """.trimIndent()

        return callClaude(systemPrompt, "Please explain these results.")
    }

    private suspend fun callClaude(systemPrompt: String, userMessage: String): String {
        val requestBody = mapOf(
            "model" to model,
            "max_tokens" to maxTokens,
            "system" to systemPrompt,
            "messages" to listOf(
                mapOf("role" to "user", "content" to userMessage)
            )
        )

        try {
            val response = claudeWebClient.post()
                .uri("/v1/messages")
                .bodyValue(requestBody)
                .retrieve()
                .awaitBody<Map<String, Any>>()

            // Log token usage
            val usage = response["usage"] as? Map<*, *>
            if (usage != null) {
                log.info(
                    "Claude API usage — input: {} tokens, output: {} tokens",
                    usage["input_tokens"],
                    usage["output_tokens"]
                )
            }

            // Extract text from response
            val content = response["content"] as? List<*>
                ?: throw ClaudeApiException("No content in Claude response")
            val firstBlock = content.firstOrNull() as? Map<*, *>
                ?: throw ClaudeApiException("Empty content block in Claude response")
            return (firstBlock["text"] as? String)?.trim()
                ?: throw ClaudeApiException("No text in Claude response content")
        } catch (e: WebClientResponseException) {
            log.error("Claude API error: {} — {}", e.statusCode, e.responseBodyAsString)
            throw ClaudeApiException("Claude API returned ${e.statusCode}", e)
        } catch (e: ClaudeApiException) {
            throw e
        } catch (e: Exception) {
            throw ClaudeApiException("Failed to call Claude API", e)
        }
    }
}
