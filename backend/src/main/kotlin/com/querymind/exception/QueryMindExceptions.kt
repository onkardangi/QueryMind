package com.querymind.exception

class UserAlreadyExistsException(email: String) : RuntimeException("User with email $email already exists")

class InvalidCredentialsException : RuntimeException("Invalid email or password")

class ConnectionNotFoundException(id: String) : RuntimeException("Connection not found: $id")

class ConnectionTestFailedException(message: String) : RuntimeException(message)

class ClaudeApiException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

class SqlBlockedException(val reason: String) : RuntimeException("SQL blocked: $reason")

class QueryExecutionException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)
