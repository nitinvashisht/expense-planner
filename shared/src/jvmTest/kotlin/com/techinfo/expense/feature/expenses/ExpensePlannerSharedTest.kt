package com.techinfo.expense.feature.expenses

import com.techinfo.expense.core.database.DatabaseDriverFactory
import com.techinfo.expense.core.di.SharedAppContainer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExpensePlannerSharedTest {

    @Test
    fun seedsDefaultCategoriesOnInit() = runTest {
        val container = SharedAppContainer(DatabaseDriverFactory())
        val categories = container.expenseRepository.observeCategories().first()
        assertTrue(categories.size >= 5)
        assertTrue(categories.any { it.id == "food" })
    }

    @Test
    fun addsListsSumsAndDeletesExpensesLocally() = runTest {
        val container = SharedAppContainer(DatabaseDriverFactory())

        val addResult = container.expenseRepository.addExpense(
            title = "Lunch",
            amountMinor = 25000L, // INR 250.00
            categoryId = "food",
            note = "Office canteen",
        )
        assertTrue(addResult.isSuccess)
        val expenseId = addResult.getOrThrow()

        val items = container.expenseRepository.observeExpenses().first()
        assertEquals(1, items.size)
        assertEquals("Lunch", items.first().title)
        assertEquals("Food & Dining", items.first().categoryName)
        assertEquals(25000L, container.expenseRepository.observeTotalAmountMinor().first())

        val deleteResult = container.expenseRepository.deleteExpense(expenseId)
        assertTrue(deleteResult.isSuccess)
        assertEquals(0, container.expenseRepository.observeExpenses().first().size)
    }

    @Test
    fun rejectsInvalidExpenseAndRecordsLocalWarningLog() = runTest {
        val container = SharedAppContainer(DatabaseDriverFactory())

        val invalid = container.expenseRepository.addExpense(
            title = "",
            amountMinor = -10L,
            categoryId = "other",
        )
        assertTrue(invalid.isFailure)

        val logs = container.logger.logs.first()
        assertTrue(logs.any { it.tag == "ExpenseRepo" })
    }

    @Test
    fun localInMemoryAuthSignsInAndOutWithoutNetwork() = runTest {
        val container = SharedAppContainer(DatabaseDriverFactory())

        val badEmail = container.authRepository.signInLocal("not-an-email", "Test")
        assertTrue(badEmail.isFailure)

        val ok = container.authRepository.signInLocal("dev@example.com", "Nitin")
        assertTrue(ok.isSuccess)
        assertEquals("Nitin", container.authRepository.currentSession.value?.displayName)

        container.authRepository.signOut()
        assertEquals(null, container.authRepository.currentSession.value)
    }

    @Test
    fun upsertsMonthlyBudgetLocally() = runTest {
        val container = SharedAppContainer(DatabaseDriverFactory())

        container.budgetRepository.setBudget("food", 500000L, "2026-12")
        container.budgetRepository.setBudget("food", 650000L, "2026-12")

        val budgets = container.budgetRepository.observeBudgets("2026-12").first()
        assertEquals(1, budgets.size)
        assertEquals(650000L, budgets.first().limitMinor)
    }
}
