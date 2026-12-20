package com.techinfo.expense.core.database

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.techinfo.expense.db.ExpenseDatabase

actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver =
        AndroidSqliteDriver(
            schema = ExpenseDatabase.Schema,
            context = context,
            name = "expense_planner.db",
        )
}
