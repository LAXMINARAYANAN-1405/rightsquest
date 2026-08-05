package com.rightsquest.app.data.repository

import com.rightsquest.app.data.model.User
import kotlinx.coroutines.delay
import javax.inject.Inject

/**
 * Placeholder auth until Firebase is configured (add google-services.json).
 * Replace with FirebaseAuth-backed implementation in Phase 1 completion.
 */
interface AuthRepository {
    suspend fun signInWithEmail(email: String, password: String): Result<User>
    suspend fun registerWithEmail(name: String, email: String, password: String): Result<User>
    suspend fun signInWithGoogle(idToken: String): Result<User>
    suspend fun sendPasswordReset(email: String): Result<Unit>
    suspend fun signOut()
}

class LocalAuthRepository @Inject constructor(
    private val userStatsDao: com.rightsquest.app.data.local.dao.UserStatsDao
) : AuthRepository {
    override suspend fun signInWithEmail(email: String, password: String): Result<User> {
        if (email.isBlank() || password.length < 6) {
            return Result.failure(IllegalArgumentException("Invalid credentials"))
        }
        delay(400)
        val user = mockUser(email)
        userStatsDao.ensureUserStatsExists(user.userId, user.totalXP, user.currentStreak)
        return Result.success(user)
    }

    override suspend fun registerWithEmail(
        name: String,
        email: String,
        password: String,
    ): Result<User> {
        if (name.isBlank() || email.isBlank() || password.length < 6) {
            return Result.failure(IllegalArgumentException("Please fill all fields"))
        }
        delay(400)
        val user = mockUser(email, name)
        userStatsDao.ensureUserStatsExists(user.userId, user.totalXP, user.currentStreak)
        return Result.success(user)
    }

    override suspend fun signInWithGoogle(idToken: String): Result<User> {
        delay(400)
        val user = mockUser("user@gmail.com", "Google User")
        userStatsDao.ensureUserStatsExists(user.userId, user.totalXP, user.currentStreak)
        return Result.success(user)
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> {
        if (email.isBlank()) return Result.failure(IllegalArgumentException("Email required"))
        delay(300)
        return Result.success(Unit)
    }

    override suspend fun signOut() = Unit

    private fun mockUser(email: String, name: String = email.substringBefore("@")) = User(
        userId = "local-${email.hashCode()}",
        name = name,
        email = email,
        preferredLanguage = "en",
        joinedDate = System.currentTimeMillis(),
        totalXP = 0,
        currentStreak = 0,
        lastActiveDate = System.currentTimeMillis(),
    )
}
