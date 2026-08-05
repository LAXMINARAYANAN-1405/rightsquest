package com.rightsquest.app.data.remote.firestore

object FirestoreCollections {
    const val USERS = "users"
    const val COMPLETED_SCENARIOS = "completed_scenarios"
    const val SAVED_SUMMARIES = "saved_summaries"
    const val CLAIMED_BOOKMARK_XP = "claimed_bookmark_xp"
    const val ACHIEVEMENTS = "achievements"

    fun userDoc(userId: String): String = "$USERS/$userId"

    fun completedScenarios(userId: String): String = "$USERS/$userId/$COMPLETED_SCENARIOS"
    fun completedScenarioDoc(userId: String, scenarioId: String): String = "$USERS/$userId/$COMPLETED_SCENARIOS/$scenarioId"

    fun savedSummaries(userId: String): String = "$USERS/$userId/$SAVED_SUMMARIES"
    fun savedSummaryDoc(userId: String, scenarioId: String): String = "$USERS/$userId/$SAVED_SUMMARIES/$scenarioId"

    fun claimedBookmarkXp(userId: String): String = "$USERS/$userId/$CLAIMED_BOOKMARK_XP"
    fun claimedBookmarkXpDoc(userId: String, scenarioId: String): String = "$USERS/$userId/$CLAIMED_BOOKMARK_XP/$scenarioId"

    fun achievements(userId: String): String = "$USERS/$userId/$ACHIEVEMENTS"
    fun achievementDoc(userId: String, achievementId: String): String = "$USERS/$userId/$ACHIEVEMENTS/$achievementId"
}
