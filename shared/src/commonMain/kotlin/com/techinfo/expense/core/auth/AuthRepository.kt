package com.techinfo.expense.core.auth

import com.techinfo.expense.core.model.AuthProvider
import com.techinfo.expense.core.model.UserSession
import com.techinfo.expense.core.telemetry.AppLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Authentication contract shared across Android and future iOS.
 * MVP uses [LocalInMemoryAuthRepository]. Phase 2 adds a Google OAuth 2.0 implementation.
 */
interface AuthRepository {
    val currentSession: StateFlow<UserSession?>
    suspend fun signInLocal(email: String, displayName: String): Result<UserSession>
    suspend fun signOut()
}

/**
 * In-memory offline authentication for MVP development and local device testing.
 * Requires zero external API keys or internet access; resets when the app process restarts.
 */
class LocalInMemoryAuthRepository(
    private val logger: AppLogger,
) : AuthRepository {

    private val _currentSession = MutableStateFlow<UserSession?>(null)
    override val currentSession: StateFlow<UserSession?> = _currentSession.asStateFlow()

    override suspend fun signInLocal(email: String, displayName: String): Result<UserSession> {
        val trimmedEmail = email.trim()
        val trimmedName = displayName.trim().ifEmpty { trimmedEmail.substringBefore("@") }

        if (trimmedEmail.isEmpty() || !trimmedEmail.contains("@")) {
            val error = IllegalArgumentException("Please enter a valid email address.")
            logger.warn(TAG, "Local sign-in rejected: invalid email format")
            return Result.failure(error)
        }

        val session = UserSession(
            userId = "local-${trimmedEmail.lowercase().hashCode()}",
            displayName = trimmedName,
            email = trimmedEmail,
            provider = AuthProvider.LOCAL_IN_MEMORY,
        )
        _currentSession.value = session
        logger.info(TAG, "Signed in locally as ${session.displayName} (in-memory MVP session)")
        return Result.success(session)
    }

    override suspend fun signOut() {
        val previous = _currentSession.value
        _currentSession.value = null
        logger.info(TAG, "Signed out local session for ${previous?.displayName ?: "unknown"}")
    }

    private companion object {
        const val TAG = "LocalAuth"
    }
}
