package com.rightsquest.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.rightsquest.app.data.local.dao.UserStatsDao
import com.rightsquest.app.data.model.User
import kotlinx.coroutines.tasks.await
import java.lang.Exception
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val userStatsDao: UserStatsDao
) : AuthRepository {

    override suspend fun signInWithEmail(email: String, password: String): Result<User> {
        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: return Result.failure(Exception("Failed to get authenticated user"))
            val user = fetchOrCreateUserInFirestore(firebaseUser)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun registerWithEmail(
        name: String,
        email: String,
        password: String
    ): Result<User> {
        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: return Result.failure(Exception("Failed to create user"))
            
            // Update profile with name
            val profileUpdates = userProfileChangeRequest {
                displayName = name
            }
            firebaseUser.updateProfile(profileUpdates).await()
            
            // Create user in Firestore
            val user = User(
                userId = firebaseUser.uid,
                name = name,
                email = email,
                preferredLanguage = "en",
                joinedDate = System.currentTimeMillis(),
                totalXP = 0,
                currentStreak = 0,
                lastActiveDate = System.currentTimeMillis()
            )
            firestore.collection("users").document(firebaseUser.uid).set(user).await()
            
            // Ensure UserStatsEntity exists in Room immediately after authentication
            userStatsDao.ensureUserStatsExists(user.userId, user.totalXP, user.currentStreak)

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signInWithGoogle(idToken: String): Result<User> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = firebaseAuth.signInWithCredential(credential).await()
            val firebaseUser = authResult.user ?: return Result.failure(Exception("Google Sign-In failed to return user"))
            val user = fetchOrCreateUserInFirestore(firebaseUser)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signOut() {
        firebaseAuth.signOut()
    }

    private suspend fun fetchOrCreateUserInFirestore(firebaseUser: com.google.firebase.auth.FirebaseUser): User {
        val uid = firebaseUser.uid
        val docRef = firestore.collection("users").document(uid)
        
        val user = try {
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                val userId = snapshot.getString("userId") ?: uid
                val name = snapshot.getString("name") ?: firebaseUser.displayName ?: firebaseUser.email?.substringBefore("@") ?: "User"
                val email = snapshot.getString("email") ?: firebaseUser.email ?: ""
                val preferredLanguage = snapshot.getString("preferredLanguage") ?: "en"
                val joinedDate = snapshot.getLong("joinedDate") ?: System.currentTimeMillis()
                val totalXP = snapshot.getLong("totalXP")?.toInt() ?: 0
                val currentStreak = snapshot.getLong("currentStreak")?.toInt() ?: 0
                val lastActiveDate = snapshot.getLong("lastActiveDate") ?: System.currentTimeMillis()
                
                val user = User(
                    userId = userId,
                    name = name,
                    email = email,
                    preferredLanguage = preferredLanguage,
                    joinedDate = joinedDate,
                    totalXP = totalXP,
                    currentStreak = currentStreak,
                    lastActiveDate = lastActiveDate
                )
                // Update lastActiveDate in background
                docRef.update("lastActiveDate", System.currentTimeMillis()).await()
                user
            } else {
                val name = firebaseUser.displayName ?: firebaseUser.email?.substringBefore("@") ?: "User"
                val user = User(
                    userId = uid,
                    name = name,
                    email = firebaseUser.email ?: "",
                    preferredLanguage = "en",
                    joinedDate = System.currentTimeMillis(),
                    totalXP = 0,
                    currentStreak = 0,
                    lastActiveDate = System.currentTimeMillis()
                )
                docRef.set(user).await()
                user
            }
        } catch (e: Exception) {
            // Fallback user if Firestore access fails/offline
            val name = firebaseUser.displayName ?: firebaseUser.email?.substringBefore("@") ?: "User"
            User(
                userId = uid,
                name = name,
                email = firebaseUser.email ?: "",
                preferredLanguage = "en",
                joinedDate = System.currentTimeMillis(),
                totalXP = 0,
                currentStreak = 0,
                lastActiveDate = System.currentTimeMillis()
            )
        }

        // Ensure UserStatsEntity exists in Room immediately after authentication
        userStatsDao.ensureUserStatsExists(user.userId, user.totalXP, user.currentStreak)

        return user
    }
}
