package com.rightsquest.app.data.remote.firestore.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.auth.FirebaseAuth
import com.google.gson.Gson
import com.rightsquest.app.data.local.dao.SyncQueueDao
import com.rightsquest.app.data.local.model.SyncEntityType
import com.rightsquest.app.data.remote.firestore.IFirestoreDataSource
import com.rightsquest.app.data.remote.firestore.dto.*
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

class FirestoreUploadWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface UploadWorkerEntryPoint {
        fun firestoreDataSource(): IFirestoreDataSource
        fun syncQueueDao(): SyncQueueDao
        fun firebaseAuth(): FirebaseAuth
    }

    private val gson = Gson()

    override suspend fun doWork(): Result {
        val appContext = applicationContext
        val entryPoint = EntryPointAccessors.fromApplication(
            appContext,
            UploadWorkerEntryPoint::class.java
        )

        val firestoreDataSource = entryPoint.firestoreDataSource()
        val syncQueueDao = entryPoint.syncQueueDao()
        val firebaseAuth = entryPoint.firebaseAuth()

        val userId = firebaseAuth.currentUser?.uid ?: "local_user"
        val pendingOperations = syncQueueDao.getPending(userId)

        if (pendingOperations.isEmpty()) {
            return Result.success()
        }

        for (op in pendingOperations) {
            syncQueueDao.markProcessing(op.queueId)
            try {
                when (op.entityType) {
                    SyncEntityType.COMPLETED_SCENARIO.name -> {
                        val dto = gson.fromJson(op.payload, CompletedScenarioFirestoreDto::class.java)
                        firestoreDataSource.saveCompletedScenario(userId, dto)
                    }
                    SyncEntityType.SAVED_SUMMARY.name -> {
                        val dto = gson.fromJson(op.payload, SavedSummaryFirestoreDto::class.java)
                        firestoreDataSource.saveSavedSummary(userId, dto)
                    }
                    SyncEntityType.CLAIMED_BOOKMARK_XP.name -> {
                        val dto = gson.fromJson(op.payload, ClaimedBookmarkXpFirestoreDto::class.java)
                        firestoreDataSource.saveClaimedBookmarkXp(userId, dto)
                    }
                    SyncEntityType.ACHIEVEMENT.name -> {
                        val dto = gson.fromJson(op.payload, AchievementFirestoreDto::class.java)
                        firestoreDataSource.saveAchievement(userId, dto)
                    }
                    SyncEntityType.USER_PROFILE.name -> {
                        val dto = gson.fromJson(op.payload, UserFirestoreDto::class.java)
                        firestoreDataSource.saveUserProfile(dto)
                    }
                    SyncEntityType.SETTINGS.name -> {
                        val settingsDto = gson.fromJson(op.payload, UserSettingsDto::class.java)
                        val currentProfile = firestoreDataSource.getUserProfile(userId)
                            ?: UserFirestoreDto(userId = userId)
                        val updatedProfile = currentProfile.copy(settings = settingsDto)
                        firestoreDataSource.saveUserProfile(updatedProfile)
                    }
                }

                // Mark completed and dequeue item upon remote write success
                syncQueueDao.markCompleted(op.queueId)
                syncQueueDao.delete(op.queueId)

            } catch (e: Exception) {
                // Mark failed and increment retry count on error
                syncQueueDao.incrementRetry(op.queueId)
            }
        }

        return Result.success()
    }
}
