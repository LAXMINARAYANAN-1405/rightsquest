package com.rightsquest.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.rightsquest.app.data.local.dao.*
import com.rightsquest.app.data.local.entity.*

@Database(
    entities = [
        ModuleEntity::class,
        LessonEntity::class,
        UserProgressEntity::class,
        LawCategoryEntity::class,
        ScenarioEntity::class,
        ScenarioStageEntity::class,
        ChoiceEntity::class,
        SummaryDataEntity::class,
        LegalFactEntity::class,
        CompletedScenariosEntity::class,
        SavedSummariesEntity::class,
        LibraryArticleEntity::class,
        UserStatsEntity::class,
        AchievementEntity::class,
        RecentActivityEntity::class,
        LearningAnalyticsEntity::class,
        ClaimedBookmarkXpEntity::class,
        SyncQueueEntity::class
    ],
    version = 6,
    exportSchema = false
)
@TypeConverters(com.rightsquest.app.data.local.TypeConverters::class)
abstract class RightsQuestDatabase : RoomDatabase() {
    abstract fun moduleDao(): ModuleDao
    abstract fun lessonDao(): LessonDao
    abstract fun userProgressDao(): UserProgressDao
    abstract fun lawCategoryDao(): LawCategoryDao
    abstract fun scenarioDao(): ScenarioDao
    abstract fun scenarioStageDao(): ScenarioStageDao
    abstract fun choiceDao(): ChoiceDao
    abstract fun summaryDao(): SummaryDao
    abstract fun legalFactDao(): LegalFactDao
    abstract fun progressDao(): ProgressDao
    abstract fun savedSummaryDao(): SavedSummaryDao
    abstract fun libraryArticleDao(): LibraryArticleDao
    abstract fun userStatsDao(): UserStatsDao
    abstract fun achievementDao(): AchievementDao
    abstract fun recentActivityDao(): RecentActivityDao
    abstract fun learningAnalyticsDao(): LearningAnalyticsDao
    abstract fun claimedBookmarkXpDao(): ClaimedBookmarkXpDao
    abstract fun syncQueueDao(): SyncQueueDao
}

