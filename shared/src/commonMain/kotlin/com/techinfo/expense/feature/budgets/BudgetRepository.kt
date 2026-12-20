package com.techinfo.expense.feature.budgets

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.techinfo.expense.core.model.Budget
import com.techinfo.expense.core.telemetry.AppLogger
import com.techinfo.expense.db.ExpenseDatabase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Shared offline-first repository for monthly category budgets.
 */
class BudgetRepository(
    database: ExpenseDatabase,
    private val logger: AppLogger,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val queries = database.expenseDatabaseQueries

    fun observeBudgets(monthKey: String): Flow<List<Budget>> =
        queries.selectBudgetsByMonth(monthKey)
            .asFlow()
            .mapToList(dispatcher)
            .map { rows ->
                rows.map { row ->
                    Budget(
                        id = row.id,
                        categoryId = row.category_id,
                        limitMinor = row.limit_minor,
                        currencyCode = row.currency_code,
                        monthKey = row.month_key,
                    )
                }
            }

    fun setBudget(
        categoryId: String,
        limitMinor: Long,
        monthKey: String,
        currencyCode: String = "INR",
    ): Result<Unit> {
        if (limitMinor <= 0L) {
            return Result.failure(IllegalArgumentException("Budget limit must be greater than zero."))
        }
        return runCatching {
            queries.upsertBudget(
                id = "bgt-$monthKey-$categoryId",
                category_id = categoryId,
                limit_minor = limitMinor,
                currency_code = currencyCode,
                month_key = monthKey,
            )
            logger.info(TAG, "Updated local budget for $categoryId ($monthKey) = $currencyCode $limitMinor minor")
        }.onFailure { throwable ->
            logger.error(TAG, "Failed to update budget for $categoryId ($monthKey)", throwable)
        }
    }

    private companion object {
        const val TAG = "BudgetRepo"
    }
}
