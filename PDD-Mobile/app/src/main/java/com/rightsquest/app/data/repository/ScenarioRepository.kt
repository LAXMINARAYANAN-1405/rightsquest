package com.rightsquest.app.data.repository

import android.content.Context
import com.rightsquest.app.data.local.dao.ChoiceDao
import com.rightsquest.app.data.local.dao.ScenarioDao
import com.rightsquest.app.data.local.dao.ScenarioStageDao
import com.rightsquest.app.data.local.dao.SummaryDao
import com.rightsquest.app.data.local.entity.ChoiceEntity
import com.rightsquest.app.data.local.entity.ScenarioEntity
import com.rightsquest.app.data.local.entity.ScenarioStageEntity
import com.rightsquest.app.data.local.entity.SummaryDataEntity
import com.rightsquest.app.data.local.model.ScenarioFullData
import com.rightsquest.app.data.local.seed.ScenarioSeedParser
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScenarioRepository @Inject constructor(
    private val scenarioDao: ScenarioDao,
    private val scenarioStageDao: ScenarioStageDao,
    private val choiceDao: ChoiceDao,
    private val summaryDao: SummaryDao,
    private val seedParser: ScenarioSeedParser
) {
    suspend fun seedIfEmpty(context: Context) {
        if (scenarioDao.count() == 0) {
            seedParser.seedFromAssets(context)
        }
    }

    fun observeScenario(id: String): Flow<ScenarioEntity?> =
        scenarioDao.getById(id)

    fun observeScenarioFullData(id: String): Flow<ScenarioFullData?> =
        scenarioDao.getScenarioFullData(id)

    fun observeScenarios(): Flow<List<ScenarioEntity>> =
        scenarioDao.getAll()

    fun observeScenariosByCategory(categoryId: String): Flow<List<ScenarioEntity>> =
        scenarioDao.getByCategory(categoryId)

    fun observeStage(scenarioId: String, localStageId: String): Flow<ScenarioStageEntity?> =
        scenarioStageDao.getStage(scenarioId, localStageId)

    suspend fun getStageSync(scenarioId: String, localStageId: String): ScenarioStageEntity? =
        scenarioStageDao.getStageSync(scenarioId, localStageId)

    fun observeChoicesForStage(stageId: String): Flow<List<ChoiceEntity>> =
        choiceDao.getByStage(stageId)

    suspend fun getChoicesForStageSync(stageId: String): List<ChoiceEntity> =
        choiceDao.getByStageSync(stageId)

    fun observeSummaryForScenario(scenarioId: String): Flow<SummaryDataEntity?> =
        summaryDao.getByScenario(scenarioId)

    suspend fun getSummaryForScenarioSync(scenarioId: String): SummaryDataEntity? =
        summaryDao.getByScenarioSync(scenarioId)
}
