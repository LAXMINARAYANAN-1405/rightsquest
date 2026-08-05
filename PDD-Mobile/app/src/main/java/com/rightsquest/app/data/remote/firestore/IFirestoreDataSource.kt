package com.rightsquest.app.data.remote.firestore

import com.rightsquest.app.data.remote.firestore.dto.*

interface IFirestoreDataSource {
    suspend fun getUserProfile(userId: String): UserFirestoreDto?
    suspend fun saveUserProfile(dto: UserFirestoreDto)
    
    suspend fun getCompletedScenarios(userId: String): List<CompletedScenarioFirestoreDto>
    suspend fun saveCompletedScenario(userId: String, dto: CompletedScenarioFirestoreDto)
    
    suspend fun getSavedSummaries(userId: String): List<SavedSummaryFirestoreDto>
    suspend fun saveSavedSummary(userId: String, dto: SavedSummaryFirestoreDto)
    suspend fun deleteSavedSummary(userId: String, scenarioId: String)
    
    suspend fun getClaimedBookmarkXp(userId: String): List<ClaimedBookmarkXpFirestoreDto>
    suspend fun saveClaimedBookmarkXp(userId: String, dto: ClaimedBookmarkXpFirestoreDto)
    
    suspend fun getAchievements(userId: String): List<AchievementFirestoreDto>
    suspend fun saveAchievement(userId: String, dto: AchievementFirestoreDto)
}
