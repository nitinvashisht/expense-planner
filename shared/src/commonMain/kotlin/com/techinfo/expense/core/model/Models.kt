package com.techinfo.expense.core.model

/**
 * Represents a locally stored expense entry.
 * Monetary values use integer minor units (e.g., paise/cents) to avoid floating-point rounding drift.
 */
data class Expense(
    val id: String,
    val title: String,
    val amountMinor: Long,
    val currencyCode: String,
    val categoryId: String,
    val categoryName: String,
    val note: String,
    val createdAtEpochMs: Long,
)

data class Category(
    val id: String,
    val name: String,
    val colorHex: String,
)

data class Budget(
    val id: String,
    val categoryId: String,
    val limitMinor: Long,
    val currencyCode: String,
    val monthKey: String,
)

data class UserSession(
    val userId: String,
    val displayName: String,
    val email: String,
    val provider: AuthProvider,
)

enum class AuthProvider {
    LOCAL_IN_MEMORY,
    GOOGLE_OAUTH2, // Phase 2: requires Google Cloud OAuth client registration
}

enum class LogLevel {
    INFO,
    WARN,
    ERROR,
    FATAL,
}

data class AppLogEntry(
    val id: Long,
    val level: LogLevel,
    val tag: String,
    val message: String,
    val stackTrace: String?,
    val createdAtEpochMs: Long,
)
