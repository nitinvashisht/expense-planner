package com.techinfo.expense.core.telemetry

import com.techinfo.expense.core.model.AppLogEntry
import com.techinfo.expense.core.model.LogLevel
import com.techinfo.expense.db.ExpenseDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.Clock

/**
 * Vendor-agnostic logging & crash-reporting contract.
 * During MVP, all entries stay strictly on the local device (no network upload).
 */
interface AppLogger {
    val logs: Flow<List<AppLogEntry>>
    fun info(tag: String, message: String)
    fun warn(tag: String, message: String, throwable: Throwable? = null)
    fun error(tag: String, message: String, throwable: Throwable? = null)
    fun fatal(tag: String, message: String, throwable: Throwable? = null)
    fun refresh()
    fun clear()
}

/**
 * Local-only logger persisted in SQLDelight (`app_log` table).
 * Keeps the latest [maxEntries] rows so on-device diagnostics stay bounded.
 */
class LocalAppLogger(
    private val database: ExpenseDatabase,
    private val maxEntries: Long = 200L,
    private val platformSink: (LogLevel, String, String, String?) -> Unit = { _, _, _, _ -> },
    private val clock: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) : AppLogger {

    private val queries = database.expenseDatabaseQueries
    private val _logs = MutableStateFlow<List<AppLogEntry>>(emptyList())
    override val logs: Flow<List<AppLogEntry>> = _logs.asStateFlow()

    init {
        refresh()
    }

    override fun info(tag: String, message: String) = record(LogLevel.INFO, tag, message, null)

    override fun warn(tag: String, message: String, throwable: Throwable?) =
        record(LogLevel.WARN, tag, message, throwable?.stackTraceToString())

    override fun error(tag: String, message: String, throwable: Throwable?) =
        record(LogLevel.ERROR, tag, message, throwable?.stackTraceToString())

    override fun fatal(tag: String, message: String, throwable: Throwable?) =
        record(LogLevel.FATAL, tag, message, throwable?.stackTraceToString())

    override fun refresh() {
        _logs.value = queries.selectRecentLogs(maxEntries).executeAsList().map { row ->
            AppLogEntry(
                id = row.id,
                level = runCatching { LogLevel.valueOf(row.level) }.getOrDefault(LogLevel.INFO),
                tag = row.tag,
                message = row.message,
                stackTrace = row.stack_trace,
                createdAtEpochMs = row.created_at_epoch_ms,
            )
        }
    }

    override fun clear() {
        queries.clearAllLogs()
        _logs.value = emptyList()
    }

    private fun record(level: LogLevel, tag: String, message: String, stackTrace: String?) {
        platformSink(level, tag, message, stackTrace)
        runCatching {
            queries.transaction {
                queries.insertLog(
                    level = level.name,
                    tag = tag,
                    message = message,
                    stack_trace = stackTrace,
                    created_at_epoch_ms = clock(),
                )
                queries.pruneLogsKeepingLatest(maxEntries)
            }
            refresh()
        }
    }
}
