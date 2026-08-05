package com.rightsquest.app.data.local.model

import androidx.room.Embedded
import androidx.room.Relation
import com.rightsquest.app.data.local.entity.*

data class LawWithScenarios(
    @Embedded val category: LawCategoryEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "categoryId"
    )
    val scenarios: List<ScenarioEntity>
)

data class StageWithChoices(
    @Embedded val stage: ScenarioStageEntity,
    @Relation(
        parentColumn = "stageId",
        entityColumn = "stageId"
    )
    val choices: List<ChoiceEntity>
)

data class ScenarioWithStages(
    @Embedded val scenario: ScenarioEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "scenarioId"
    )
    val stages: List<ScenarioStageEntity>
)

data class ScenarioFullData(
    @Embedded val scenario: ScenarioEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "scenarioId",
        entity = ScenarioStageEntity::class
    )
    val stages: List<StageWithChoices>,
    @Relation(
        parentColumn = "id",
        entityColumn = "scenarioId"
    )
    val summary: SummaryDataEntity?
)
