package com.rightsquest.app.di

import android.content.Context
import androidx.room.Room
import com.rightsquest.app.data.local.RightsQuestDatabase
import com.rightsquest.app.data.local.dao.*
import com.rightsquest.app.data.local.seed.ScenarioSeedParser
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): RightsQuestDatabase =
        Room.databaseBuilder(context, RightsQuestDatabase::class.java, "rightsquest.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideModuleDao(db: RightsQuestDatabase): ModuleDao = db.moduleDao()

    @Provides
    fun provideLessonDao(db: RightsQuestDatabase): LessonDao = db.lessonDao()

    @Provides
    fun provideUserProgressDao(db: RightsQuestDatabase): UserProgressDao = db.userProgressDao()

    @Provides
    fun provideLawCategoryDao(db: RightsQuestDatabase): LawCategoryDao = db.lawCategoryDao()

    @Provides
    fun provideScenarioDao(db: RightsQuestDatabase): ScenarioDao = db.scenarioDao()

    @Provides
    fun provideScenarioStageDao(db: RightsQuestDatabase): ScenarioStageDao = db.scenarioStageDao()

    @Provides
    fun provideChoiceDao(db: RightsQuestDatabase): ChoiceDao = db.choiceDao()

    @Provides
    fun provideSummaryDao(db: RightsQuestDatabase): SummaryDao = db.summaryDao()

    @Provides
    fun provideLegalFactDao(db: RightsQuestDatabase): LegalFactDao = db.legalFactDao()

    @Provides
    fun provideProgressDao(db: RightsQuestDatabase): ProgressDao = db.progressDao()

    @Provides
    fun provideSavedSummaryDao(db: RightsQuestDatabase): SavedSummaryDao = db.savedSummaryDao()

    @Provides
    fun provideLibraryArticleDao(db: RightsQuestDatabase): LibraryArticleDao = db.libraryArticleDao()

    @Provides
    fun provideUserStatsDao(db: RightsQuestDatabase): UserStatsDao = db.userStatsDao()

    @Provides
    fun provideAchievementDao(db: RightsQuestDatabase): AchievementDao = db.achievementDao()

    @Provides
    fun provideRecentActivityDao(db: RightsQuestDatabase): RecentActivityDao = db.recentActivityDao()

    @Provides
    fun provideLearningAnalyticsDao(db: RightsQuestDatabase): LearningAnalyticsDao = db.learningAnalyticsDao()

    @Provides
    fun provideClaimedBookmarkXpDao(db: RightsQuestDatabase): ClaimedBookmarkXpDao = db.claimedBookmarkXpDao()

    @Provides
    fun provideSyncQueueDao(db: RightsQuestDatabase): SyncQueueDao = db.syncQueueDao()

    @Provides
    @Singleton
    fun provideScenarioSeedParser(db: RightsQuestDatabase): ScenarioSeedParser =
        ScenarioSeedParser(db)
}
