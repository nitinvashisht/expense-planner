package com.techinfo.expense.core.di

import com.techinfo.expense.core.auth.AuthRepository
import com.techinfo.expense.core.auth.LocalInMemoryAuthRepository
import com.techinfo.expense.core.database.DatabaseDriverFactory
import com.techinfo.expense.core.database.ExpenseDatabaseProvider
import com.techinfo.expense.core.model.LogLevel
import com.techinfo.expense.core.telemetry.AppLogger
import com.techinfo.expense.core.telemetry.LocalAppLogger
import com.techinfo.expense.db.ExpenseDatabase
import com.techinfo.expense.feature.budgets.BudgetRepository
import com.techinfo.expense.feature.expenses.ExpenseRepository

/**
 * Lightweight dependency graph shared by Android now and future iOS.
 * Keeps MVP free of heavy DI framework boilerplate while isolating wiring in one place.
 */
class SharedAppContainer(
    driverFactory: DatabaseDriverFactory,
    platformLogSink: (LogLevel, String, String, String?) -> Unit = { _, _, _, _ -> },
) {
    val database: ExpenseDatabase = ExpenseDatabaseProvider.createDatabase(driverFactory)
    val logger: AppLogger = LocalAppLogger(database = database, platformSink = platformLogSink)
    val authRepository: AuthRepository = LocalInMemoryAuthRepository(logger = logger)
    val expenseRepository: ExpenseRepository = ExpenseRepository(database = database, logger = logger)
    val budgetRepository: BudgetRepository = BudgetRepository(database = database, logger = logger)
}
