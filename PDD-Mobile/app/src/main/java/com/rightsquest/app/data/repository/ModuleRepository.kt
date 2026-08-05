package com.rightsquest.app.data.repository

import com.rightsquest.app.data.local.dao.LessonDao
import com.rightsquest.app.data.local.dao.ModuleDao
import com.rightsquest.app.data.model.Module
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ModuleRepository @Inject constructor(
    private val moduleDao: ModuleDao,
    private val lessonDao: LessonDao,
) {
    fun observeModules(): Flow<List<Module>> =
        moduleDao.observeAll().map { entities ->
            entities.map { entity ->
                Module(
                    moduleId = entity.moduleId,
                    titleEn = entity.titleEn,
                    titleTa = entity.titleTa,
                    category = entity.category,
                    difficulty = entity.difficulty,
                    isLocked = entity.isLocked,
                    lessons = emptyList(),
                    totalXP = entity.totalXP,
                )
            }
        }
}
