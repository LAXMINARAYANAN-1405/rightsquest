package com.rightsquest.app.data.repository

import com.rightsquest.app.data.local.dao.LawCategoryDao
import com.rightsquest.app.data.local.entity.LawCategoryEntity
import com.rightsquest.app.data.local.model.LawWithScenarios
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LearnRepository @Inject constructor(
    private val lawCategoryDao: LawCategoryDao
) {
    fun observeCategories(): Flow<List<LawCategoryEntity>> =
        lawCategoryDao.getAll()

    fun observeCategoriesWithScenarios(): Flow<List<LawWithScenarios>> =
        lawCategoryDao.getLawsWithScenarios()

    fun observeCategory(id: String): Flow<LawCategoryEntity?> =
        lawCategoryDao.getById(id)

    suspend fun seedCategories(categories: List<LawCategoryEntity>) {
        lawCategoryDao.insertAll(categories)
    }
}
