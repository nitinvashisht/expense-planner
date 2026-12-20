package com.techinfo.expense

import android.app.Application
import android.util.Log
import com.techinfo.expense.core.database.DatabaseDriverFactory
import com.techinfo.expense.core.di.SharedAppContainer
import com.techinfo.expense.core.model.LogLevel
import com.techinfo.expense.core.telemetry.AppLogger

/**
 * Application entry point wiring the shared KMP container and local-only crash handler.
 */
class ExpenseApp : Application() {

    lateinit var container: SharedAppContainer
        private set

    override fun onCreate() {
        super.onCreate()

        container = SharedAppContainer(
            driverFactory = DatabaseDriverFactory(applicationContext),
            platformLogSink = { level, tag, message, stackTrace ->
                val fullMessage = if (stackTrace.isNullOrBlank()) message else "$message\n$stackTrace"
                when (level) {
                    LogLevel.INFO -> Log.i(tag, fullMessage)
                    LogLevel.WARN -> Log.w(tag, fullMessage)
                    LogLevel.ERROR, LogLevel.FATAL -> Log.e(tag, fullMessage)
                }
            },
        )

        installLocalCrashHandler(container.logger)
        container.logger.info(TAG, "Expense Planner MVP started (offline-only, local SQLite logging enabled)")
    }

    private fun installLocalCrashHandler(logger: AppLogger) {
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                logger.fatal(
                    tag = "CrashHandler",
                    message = "Uncaught exception on thread '${thread.name}': ${throwable.message}",
                    throwable = throwable,
                )
            }
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    private companion object {
        const val TAG = "ExpenseApp"
    }
}
