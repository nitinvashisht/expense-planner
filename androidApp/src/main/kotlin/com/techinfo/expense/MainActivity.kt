package com.techinfo.expense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.techinfo.expense.core.di.SharedAppContainer
import com.techinfo.expense.core.model.AppLogEntry
import com.techinfo.expense.core.model.Category
import com.techinfo.expense.core.model.Expense
import com.techinfo.expense.core.model.LogLevel
import com.techinfo.expense.core.model.MoneyFormatter
import com.techinfo.expense.ui.theme.ExpensePlannerTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as ExpenseApp).container
        setContent {
            ExpensePlannerTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ExpensePlannerRoot(container)
                }
            }
        }
    }
}

@Composable
private fun ExpensePlannerRoot(container: SharedAppContainer) {
    val session by container.authRepository.currentSession.collectAsState()
    if (session == null) {
        LocalSignInScreen(container)
    } else {
        MainTabsScreen(container = container, userName = session?.displayName.orEmpty())
    }
}

@Composable
private fun LocalSignInScreen(container: SharedAppContainer) {
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Expense Planner", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Offline-first MVP • Local in-memory sign-in only (no internet required)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Display Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = null
            },
            label = { Text("Email (local profile only)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        errorMessage?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                scope.launch {
                    val result = container.authRepository.signInLocal(email = email, displayName = name)
                    errorMessage = result.exceptionOrNull()?.message
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Continue Offline")
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Phase 2 will add optional Google OAuth 2.0 sign-in.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainTabsScreen(container: SharedAppContainer, userName: String) {
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    val expenses by container.expenseRepository.observeExpenses().collectAsState(initial = emptyList())
    val totalMinor by container.expenseRepository.observeTotalAmountMinor().collectAsState(initial = 0L)
    val categories by container.expenseRepository.observeCategories().collectAsState(initial = emptyList())
    val logs by container.logger.logs.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(if (selectedTab == 0) "Expenses" else "Local Diagnostics")
                        Text("Signed in: $userName (local)", style = MaterialTheme.typography.labelSmall)
                    }
                },
                actions = {
                    IconButton(onClick = { scope.launch { container.authRepository.signOut() } }) {
                        Icon(Icons.Default.Logout, contentDescription = "Sign out")
                    }
                },
            )
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add expense")
                }
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.ReceiptLong, contentDescription = null) },
                    label = { Text("Expenses") },
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = {
                        container.logger.refresh()
                        selectedTab = 1
                    },
                    icon = { Icon(Icons.Default.BugReport, contentDescription = null) },
                    label = { Text("Logs (${logs.size})") },
                )
            }
        },
    ) { padding ->
        if (selectedTab == 0) {
            ExpensesContent(
                modifier = Modifier.padding(padding),
                expenses = expenses,
                totalMinor = totalMinor,
                onDelete = { id -> container.expenseRepository.deleteExpense(id) },
            )
        } else {
            DiagnosticsContent(
                modifier = Modifier.padding(padding),
                logs = logs,
                onLogTestError = {
                    container.logger.error(
                        tag = "DiagnosticsUI",
                        message = "Manual test error logged locally",
                        throwable = IllegalStateException("Sample local-only exception"),
                    )
                },
                onClearLogs = { container.logger.clear() },
            )
        }
    }

    if (showAddDialog) {
        AddExpenseDialog(
            categories = categories,
            onDismiss = { showAddDialog = false },
            onSave = { title, amountMinor, categoryId, note ->
                val result = container.expenseRepository.addExpense(
                    title = title,
                    amountMinor = amountMinor,
                    categoryId = categoryId,
                    note = note,
                )
                if (result.isSuccess) {
                    showAddDialog = false
                }
                result.exceptionOrNull()?.message
            },
        )
    }
}

@Composable
private fun ExpensesContent(
    modifier: Modifier,
    expenses: List<Expense>,
    totalMinor: Long,
    onDelete: (String) -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Total Local Spending", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    MoneyFormatter.formatMinorUnits(totalMinor, "INR"),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text("Stored on device via SQLDelight (SQLite)", style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(Modifier.height(16.dp))
        if (expenses.isEmpty()) {
            Text(
                "No expenses recorded yet. Tap + to add your first local expense.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(expenses, key = { it.id }) { expense ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(expense.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    expense.categoryName + if (expense.note.isNotBlank()) " • ${expense.note}" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                MoneyFormatter.formatMinorUnits(expense.amountMinor, expense.currencyCode),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            IconButton(onClick = { onDelete(expense.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete expense")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticsContent(
    modifier: Modifier,
    logs: List<AppLogEntry>,
    onLogTestError: () -> Unit,
    onClearLogs: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(
            "All errors and uncaught crashes are stored locally in SQLite (no cloud telemetry).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onLogTestError) {
                Text("Log Test Error")
            }
            OutlinedButton(onClick = onClearLogs) {
                Text("Clear Logs")
            }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(logs, key = { it.id }) { entry ->
                val badgeColor = when (entry.level) {
                    LogLevel.FATAL, LogLevel.ERROR -> MaterialTheme.colorScheme.error
                    LogLevel.WARN -> MaterialTheme.colorScheme.tertiary
                    LogLevel.INFO -> MaterialTheme.colorScheme.primary
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "[${entry.level}] ${entry.tag}",
                            color = badgeColor,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(entry.message, style = MaterialTheme.typography.bodySmall)
                        entry.stackTrace?.let { trace ->
                            Spacer(Modifier.height(4.dp))
                            Text(
                                trace.lineSequence().take(4).joinToString("\n"),
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddExpenseDialog(
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (title: String, amountMinor: Long, categoryId: String, note: String) -> String?,
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var selectedCategory by remember(categories) { mutableStateOf(categories.firstOrNull()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Expense") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMessage = null
                    },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorMessage = null
                    },
                    label = { Text("Amount (INR)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = selectedCategory?.name ?: "Other",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    selectedCategory = category
                                    expanded = false
                                },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amountMinor = MoneyFormatter.parseToMinorUnits(amountText)
                    if (amountMinor == null || amountMinor <= 0L) {
                        errorMessage = "Enter a valid amount (e.g., 125.50)."
                    } else {
                        errorMessage = onSave(
                            title,
                            amountMinor,
                            selectedCategory?.id ?: "other",
                            note,
                        )
                    }
                },
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
