package com.rightsquest.app.data.local.seed

import android.util.Log
import com.rightsquest.app.data.local.RightsQuestDatabase
import com.rightsquest.app.data.local.model.ScenarioFullData
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseVerifier @Inject constructor(
    private val db: RightsQuestDatabase
) {
    companion object {
        private const val TAG_SEEDER = "ASSET_SEEDER"
        private const val TAG_VERIFY = "ROOM_VERIFY"
        private const val TAG_DEBUG = "SCENARIO_DEBUG"
    }

    suspend fun verifyDatabase() {
        Log.d(TAG_VERIFY, "Starting database verification...")

        try {
            val categoryCount = db.lawCategoryDao().count()
            val scenarioCount = db.scenarioDao().count()
            val stageCount = db.scenarioStageDao().count()
            val choiceCount = db.choiceDao().count()
            val summaryCount = db.summaryDao().count()

            Log.i(TAG_VERIFY, "--- DATABASE COUNTS ---")
            Log.i(TAG_VERIFY, "Law Categories: $categoryCount")
            Log.i(TAG_VERIFY, "Scenarios: $scenarioCount")
            Log.i(TAG_VERIFY, "Scenario Stages: $stageCount")
            Log.i(TAG_VERIFY, "Choices: $choiceCount")
            Log.i(TAG_VERIFY, "Summaries: $summaryCount")

            if (scenarioCount > 0) {
                val fullData = db.scenarioDao().getFirstScenarioFullDataSync()
                if (fullData != null) {
                    logScenarioFullData(fullData)
                    verifyScenarioGraph(fullData)
                } else {
                    Log.w(TAG_VERIFY, "Scenario count is $scenarioCount but could not load first scenario full data")
                }
            } else {
                Log.w(TAG_SEEDER, "Database is EMPTY. Scenarios not seeded.")
            }
            
            verifyIntegrity()

        } catch (e: Exception) {
            Log.e(TAG_VERIFY, "Verification failed with exception", e)
        }
    }

    private fun logScenarioFullData(data: ScenarioFullData) {
        val scenario = data.scenario
        val stages = data.stages
        
        Log.i(TAG_DEBUG, "--- SAMPLE SCENARIO: ${scenario.titleEn} ---")
        Log.i(TAG_DEBUG, "ID: ${scenario.id}")
        Log.i(TAG_DEBUG, "Stages count: ${stages.size}")
        Log.i(TAG_DEBUG, "Summary exists: ${data.summary != null}")
        
        if (stages.isNotEmpty()) {
            val firstStageWithChoices = stages.first()
            val firstStage = firstStageWithChoices.stage
            Log.i(TAG_DEBUG, "First stage type: ${firstStage.type}")
            Log.i(TAG_DEBUG, "First stage localId: ${firstStage.localStageId}")
            
            val choices = firstStageWithChoices.choices
            Log.i(TAG_DEBUG, "First stage choices count: ${choices.size}")
            if (choices.isNotEmpty()) {
                Log.i(TAG_DEBUG, "First choice text: ${choices.first().textEn}")
                Log.i(TAG_DEBUG, "First choice leads to: ${choices.first().nextStageId}")
            }
        }
    }

    private fun verifyScenarioGraph(data: ScenarioFullData) {
        val scenarioId = data.scenario.id
        val stages = data.stages
        val stageIds = stages.map { it.stage.localStageId }.toSet()
        
        var orphans = 0
        var brokenLinks = 0
        
        stages.forEach { stageWithChoices ->
            stageWithChoices.choices.forEach { choice ->
                if (choice.nextStageId.isNotEmpty() && choice.nextStageId !in stageIds) {
                    Log.e(TAG_DEBUG, "Broken link in $scenarioId: Stage ${stageWithChoices.stage.localStageId} choice ${choice.localChoiceId} leads to missing stage ${choice.nextStageId}")
                    brokenLinks++
                }
            }
        }

        // Check for empty graphs
        if (stages.isEmpty()) {
            Log.e(TAG_DEBUG, "Empty scenario graph for $scenarioId")
        }

        Log.i(TAG_VERIFY, "Graph check for $scenarioId: $brokenLinks broken links, stages present: ${stages.size}")
    }
    
    private suspend fun verifyIntegrity() {
        val allScenarios = db.scenarioDao().getAllScenarioFullDataSync()
        var totalBrokenLinks = 0
        
        allScenarios.forEach { data ->
            val stageIds = data.stages.map { it.stage.localStageId }.toSet()
            data.stages.forEach { swc ->
                swc.choices.forEach { choice ->
                    if (choice.nextStageId.isNotEmpty() && choice.nextStageId !in stageIds) {
                        totalBrokenLinks++
                    }
                }
            }
        }
        
        if (totalBrokenLinks > 0) {
            Log.e(TAG_VERIFY, "INTEGRITY FAILURE: Found $totalBrokenLinks total broken nextStageId links across all scenarios")
        } else {
            Log.i(TAG_VERIFY, "Integrity check passed: No broken nextStageId links found.")
        }
    }
}
