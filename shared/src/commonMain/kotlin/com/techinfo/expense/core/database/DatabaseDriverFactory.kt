package com.techinfo.expense.core.database

import app.cash.sqldelight.db.SqlDriver
import com.techinfo.expense.db.ExpenseDatabase

/**
 * Platform-specific SQLite driver factory.
 * - Android: AndroidSqliteDriver
 * - JVM tests: JdbcSqliteDriver (in-memory)
 * - Phase 2 iOS: NativeSqliteDriver
 */
expect class DatabaseDriverFactory {
    fun createDriver(): SqlDriver
}

object ExpenseDatabaseProvider {
    fun createDatabase(driverFactory: DatabaseDriverFactory): ExpenseDatabase {
        val driver = driverFactory.createDriver()
        val database = ExpenseDatabase(driver)
        seedDefaultCategories(database)
        return database
    }

    internal fun seedDefaultCategories(database: ExpenseDatabase) {
        val queries = database.expenseDatabaseQueries
        val defaults = listOf(
            Triple("food", "Food & Dining", "#E65100"),
            Triple("transport", "Transport", "#1565C0"),
            Triple("bills", "Bills & Utilities", "#2E7D32"),
            Triple("shopping", "Shopping", "#6A1B9A"),
            Triple("other", "Other", "#455A64"),
        )
        queries.transaction {
            defaults.forEach { (id, name, color) ->
                queries.insertCategory(id = id, name = name, color_hex = color)
            }
        }
    }
}
