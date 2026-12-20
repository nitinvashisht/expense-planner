package com.techinfo.expense.core.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.techinfo.expense.db.ExpenseDatabase

actual class DatabaseDriverFactory(
    private val jdbcUrl: String = JdbcSqliteDriver.IN_MEMORY,
) {
    actual fun createDriver(): SqlDriver {
        val driver = JdbcSqliteDriver(jdbcUrl)
        ExpenseDatabase.Schema.create(driver)
        return driver
    }
}
