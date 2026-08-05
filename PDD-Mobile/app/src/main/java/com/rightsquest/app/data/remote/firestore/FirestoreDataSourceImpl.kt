package com.rightsquest.app.data.remote.firestore

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.rightsquest.app.data.remote.firestore.dto.*
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreDataSourceImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : IFirestoreDataSource {

    override suspend fun getUserProfile(userId: String): UserFirestoreDto? {
        if (userId.isBlank()) return null
        return try {
            val snapshot = firestore.document(FirestoreCollections.userDoc(userId)).get().await()
            if (snapshot.exists()) {
                snapshot.toObject(UserFirestoreDto::class.java)
            } else null
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun saveUserProfile(dto: UserFirestoreDto) {
        if (dto.userId.isBlank()) return
        try {
            firestore.document(FirestoreCollections.userDoc(dto.userId))
                .set(dto, SetOptions.merge())
                .await()
        } catch (e: Exception) {
            // Handled via local sync queue in later sprint
        }
    }

    override suspend fun getCompletedScenarios(userId: String): List<CompletedScenarioFirestoreDto> {
        if (userId.isBlank()) return emptyList()
        return try {
            val snapshot = firestore.collection(FirestoreCollections.completedScenarios(userId)).get().await()
            snapshot.toObjects(CompletedScenarioFirestoreDto::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun saveCompletedScenario(userId: String, dto: CompletedScenarioFirestoreDto) {
        if (userId.isBlank() || dto.scenarioId.isBlank()) return
        try {
            firestore.document(FirestoreCollections.completedScenarioDoc(userId, dto.scenarioId))
                .set(dto, SetOptions.merge())
                .await()
        } catch (e: Exception) {
            // Handled via local sync queue in later sprint
        }
    }

    override suspend fun getSavedSummaries(userId: String): List<SavedSummaryFirestoreDto> {
        if (userId.isBlank()) return emptyList()
        return try {
            val snapshot = firestore.collection(FirestoreCollections.savedSummaries(userId)).get().await()
            snapshot.toObjects(SavedSummaryFirestoreDto::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun saveSavedSummary(userId: String, dto: SavedSummaryFirestoreDto) {
        if (userId.isBlank() || dto.scenarioId.isBlank()) return
        try {
            firestore.document(FirestoreCollections.savedSummaryDoc(userId, dto.scenarioId))
                .set(dto, SetOptions.merge())
                .await()
        } catch (e: Exception) {
            // Handled via local sync queue in later sprint
        }
    }

    override suspend fun deleteSavedSummary(userId: String, scenarioId: String) {
        if (userId.isBlank() || scenarioId.isBlank()) return
        try {
            firestore.document(FirestoreCollections.savedSummaryDoc(userId, scenarioId))
                .delete()
                .await()
        } catch (e: Exception) {
            // Handled via local sync queue in later sprint
        }
    }

    override suspend fun getClaimedBookmarkXp(userId: String): List<ClaimedBookmarkXpFirestoreDto> {
        if (userId.isBlank()) return emptyList()
        return try {
            val snapshot = firestore.collection(FirestoreCollections.claimedBookmarkXp(userId)).get().await()
            snapshot.toObjects(ClaimedBookmarkXpFirestoreDto::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun saveClaimedBookmarkXp(userId: String, dto: ClaimedBookmarkXpFirestoreDto) {
        if (userId.isBlank() || dto.scenarioId.isBlank()) return
        try {
            firestore.document(FirestoreCollections.claimedBookmarkXpDoc(userId, dto.scenarioId))
                .set(dto, SetOptions.merge())
                .await()
        } catch (e: Exception) {
            // Handled via local sync queue in later sprint
        }
    }

    override suspend fun getAchievements(userId: String): List<AchievementFirestoreDto> {
        if (userId.isBlank()) return emptyList()
        return try {
            val snapshot = firestore.collection(FirestoreCollections.achievements(userId)).get().await()
            snapshot.toObjects(AchievementFirestoreDto::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun saveAchievement(userId: String, dto: AchievementFirestoreDto) {
        if (userId.isBlank() || dto.achievementId.isBlank()) return
        try {
            firestore.document(FirestoreCollections.achievementDoc(userId, dto.achievementId))
                .set(dto, SetOptions.merge())
                .await()
        } catch (e: Exception) {
            // Handled via local sync queue in later sprint
        }
    }
}
