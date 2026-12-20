package com.techinfo.expense.feature.expenses

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import com.techinfo.expense.core.model.Category
import com.techinfo.expense.core.model.Expense
import com.techinfo.expense.core.telemetry.AppLogger
import com.techinfo.expense.db.ExpenseDatabase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlin.random.Random

/**
 * Shared offline-first repository for expenses and categories.
 * Consumed by Jetpack Compose (`androidApp`) now and SwiftUI (`iosApp`) later.
 */
class ExpenseRepository(
    database: ExpenseDatabase,
    private val logger: AppLogger,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) {
    private val queries = database.expenseDatabaseQueries

    fun observeExpenses(): Flow<List<Expense>> =
        queries.selectAllExpenses()
            .asFlow()
            .mapToList(dispatcher)
            .map { rows ->
                rows.map { row ->
                    Expense(
                        id = row.id,
                        title = row.title,
                        amountMinor = row.amount_minor,
                        currencyCode = row.currency_code,
                        categoryId = row.category_id,
                        categoryName = row.category_name,
                        note = row.note,
                        createdAtEpochMs = row.created_at_epoch_ms,
                    )
                }
            }

    fun observeTotalAmountMinor(): Flow<Long> =
        queries.selectTotalAmountMinor()
            .asFlow()
            .mapToOne(dispatcher)

    fun observeCategories(): Flow<List<Category>> =
        queries.selectAllCategories()
            .asFlow()
            .mapToList(dispatcher)
            .map { rows ->
                rows.map { row ->
                    Category(
                        id = row.id,
                        name = row.name,
                        colorHex = row.color_hex,
                    )
                }
            }

    fun addExpense(
        title: String,
        amountMinor: Long,
        categoryId: String,
        currencyCode: String = "INR",
        note: String = "",
    ): Result<String> {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            val err = IllegalArgumentException("Expense title is required.")
            logger.warn(TAG, "Add expense rejected: empty title")
            return Result.failure(err)
        }
        if (amountMinor <= 0L) {
            val err = IllegalArgumentException("Amount must be greater than zero.")
            logger.warn(TAG, "Add expense rejected: non-positive amount=$amountMinor")
            return Result.failure(err)
        }

        val id = "exp-${clock()}-${Random.nextInt(1000, 9999)}"
        return runCatching {
            queries.insertExpense(
                id = id,
                title = cleanTitle,
                amount_minor = amountMinor,
                currency_code = currencyCode,
                category_id = categoryId,
                note = note.trim(),
                created_at_epoch_ms = clock(),
            )
            logger.info(TAG, "Saved local expense '$cleanTitle' ($currencyCode $amountMinor minor units)")
            id
        }.onFailure { throwable ->
            logger.error(TAG, "Failed to insert expense '$cleanTitle'", throwable)
        }
    }

    fun deleteExpense(id: String): Result<Unit> =
        runCatching {
            queries.deleteExpenseById(id)
            logger.info(TAG, "Deleted local expense id=$id")
        }.onFailure { throwable ->
            logger.error(TAG, "Failed to delete expense id=$id", throwable)
        }

    private companion object {
        const val TAG = "ExpenseRepo"
    }
}
