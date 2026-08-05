package com.rightsquest.app.data.local.seed

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rightsquest.app.data.local.RightsQuestDatabase
import com.rightsquest.app.data.local.entity.*
import com.rightsquest.app.data.model.OutcomeType
import com.rightsquest.app.data.model.ScenarioStageType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStreamReader

class ScenarioSeedParser(private val db: RightsQuestDatabase) {

    companion object {
        private const val TAG = "ASSET_SEEDER"
    }

    private val gson = Gson()

    /**
     * Seeds the database by reading JSON files from the Android assets/seed directory.
     */
    suspend fun seedFromAssets(context: Context): Boolean = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Starting database seeding from assets...")

            val assetManager = context.assets
            
            // 1. Parse Categories
            val categoriesJson = assetManager.open("seed/categories.json").use { inputStream ->
                InputStreamReader(inputStream).readText()
            }
            val categoriesType = object : TypeToken<List<LawCategoryEntity>>() {}.type
            val categories: List<LawCategoryEntity> = gson.fromJson(categoriesJson, categoriesType)
            Log.d(TAG, "Parsed ${categories.size} categories from assets.")

            // 2. Parse Legal Facts
            val factsJson = assetManager.open("seed/legal_facts.json").use { inputStream ->
                InputStreamReader(inputStream).readText()
            }
            val factsType = object : TypeToken<List<LegalFactEntity>>() {}.type
            val facts: List<LegalFactEntity> = gson.fromJson(factsJson, factsType)
            Log.d(TAG, "Parsed ${facts.size} legal facts from assets.")

            // 3. Parse Scenarios
            val scenarioFiles = assetManager.list("seed")?.filter { it.startsWith("scenarios_") && it.endsWith(".json") } ?: emptyList()
            val allParsedScenarios = mutableListOf<ParsedScenarioFull>()

            for (fileName in scenarioFiles) {
                Log.d(TAG, "Parsing scenario file: $fileName")
                val json = assetManager.open("seed/$fileName").use { it.reader().readText() }
                val scenarioListType = object : TypeToken<List<ScenarioJson>>() {}.type
                val scenarioJsons: List<ScenarioJson> = gson.fromJson(json, scenarioListType)
                
                for (sj in scenarioJsons) {
                    allParsedScenarios.add(sj.toFullData())
                }
            }
            Log.d(TAG, "Parsed ${allParsedScenarios.size} total scenarios from assets.")

            // 4. Execute Database Insertion
            db.withTransaction {
                try {
                    // We only seed if specific tables are empty to avoid double-seeding, 
                    // though the caller (ScenarioRepository) usually checks this.
                    // For safety in this transaction, we can clear or skip.
                    // The requirement says "Ensure seeding only happens once if DB already contains data."
                    // Repository handles the check, so we just proceed here.

                    db.lawCategoryDao().insertAll(categories)
                    db.legalFactDao().insertAll(facts)

                    for (ps in allParsedScenarios) {
                        db.scenarioDao().insert(ps.scenario)
                        db.scenarioStageDao().insertAll(ps.stages)
                        db.choiceDao().insertAll(ps.choices)
                        if (ps.summary != null) {
                            db.summaryDao().insert(ps.summary)
                        }
                    }
                    Log.i(TAG, "Database seeded successfully from assets!")

                    // ROOM_VERIFY block
                    val categoryCount = db.lawCategoryDao().count()
                    val scenarioCount = db.scenarioDao().count()
                    val stageCount = db.scenarioStageDao().count()
                    val choiceCount = db.choiceDao().count()
                    val summaryCount = db.summaryDao().count()
                    val factCount = db.legalFactDao().count()

                    Log.i("ROOM_VERIFY", "==================================================")
                    Log.i("ROOM_VERIFY", "DATABASE SEEDING VERIFICATION SUMMARY:")
                    Log.i("ROOM_VERIFY", "* Laws (Categories): $categoryCount (Expected: 4)")
                    Log.i("ROOM_VERIFY", "* Scenarios: $scenarioCount (Expected: 20)")
                    Log.i("ROOM_VERIFY", "* Stages: $stageCount")
                    Log.i("ROOM_VERIFY", "* Choices: $choiceCount")
                    Log.i("ROOM_VERIFY", "* Summaries: $summaryCount (Expected: 20)")
                    Log.i("ROOM_VERIFY", "* Legal Facts: $factCount (Expected: 104)")
                    Log.i("ROOM_VERIFY", "==================================================")
                } catch (e: Exception) {
                    Log.e(TAG, "Error during database insertion transaction", e)
                    throw e
                }
            }

            return@withContext true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to seed database from assets", e)
            return@withContext false
        }
    }

    /**
     * Data classes for JSON parsing
     */
    private data class ScenarioJson(
        val scenario: ScenarioEntity,
        val stages: List<StageJson>,
        val summary: SummaryDataEntity?
    ) {
        fun toFullData(): ParsedScenarioFull {
            val scenarioId = scenario.id
            val flatStages = mutableListOf<ScenarioStageEntity>()
            val flatChoices = mutableListOf<ChoiceEntity>()

            for (sj in stages) {
                val stageId = "$scenarioId-${sj.localStageId}"
                flatStages.add(
                    ScenarioStageEntity(
                        stageId = stageId,
                        scenarioId = scenarioId,
                        localStageId = sj.localStageId,
                        type = sj.type,
                        titleEn = sj.titleEn,
                        titleTa = sj.titleTa,
                        textEn = sj.textEn,
                        textTa = sj.textTa,
                        outcomeType = sj.outcomeType
                    )
                )

                for (cj in sj.choices) {
                    flatChoices.add(
                        ChoiceEntity(
                            choiceId = "$stageId-${cj.localChoiceId}",
                            stageId = stageId,
                            localChoiceId = cj.localChoiceId,
                            textEn = cj.textEn,
                            textTa = cj.textTa,
                            nextStageId = cj.nextStageId
                        )
                    )
                }
            }

            return ParsedScenarioFull(scenario, flatStages, flatChoices, summary)
        }
    }

    private data class StageJson(
        val localStageId: String,
        val type: ScenarioStageType,
        val titleEn: String,
        val titleTa: String,
        val textEn: String,
        val textTa: String,
        val outcomeType: OutcomeType?,
        val choices: List<ChoiceJson>
    )

    private data class ChoiceJson(
        val localChoiceId: String,
        val textEn: String,
        val textTa: String,
        val nextStageId: String
    )

    data class ParsedScenarioFull(
        val scenario: ScenarioEntity,
        val stages: List<ScenarioStageEntity>,
        val choices: List<ChoiceEntity>,
        val summary: SummaryDataEntity?
    )
    
    // Kept for backward compatibility if needed, but updated to use Assets
    suspend fun seedFromLocalPaths(context: Context): Boolean = seedFromAssets(context)
}
