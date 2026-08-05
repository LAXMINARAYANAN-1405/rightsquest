package com.rightsquest.app.data.repository

import com.rightsquest.app.data.local.dao.LibraryArticleDao
import com.rightsquest.app.data.local.entity.LibraryArticleEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LibraryRepository @Inject constructor(
    private val libraryArticleDao: LibraryArticleDao
) {
    fun observeArticles(): Flow<List<LibraryArticleEntity>> =
        libraryArticleDao.observeAll()

    fun observeArticlesByCategory(category: String): Flow<List<LibraryArticleEntity>> =
        libraryArticleDao.observeByCategory(category)

    fun observeBookmarkedArticles(): Flow<List<LibraryArticleEntity>> =
        libraryArticleDao.observeBookmarked()

    suspend fun setBookmarked(articleId: String, isBookmarked: Boolean) {
        libraryArticleDao.updateBookmarkStatus(articleId, isBookmarked)
    }

    suspend fun insertArticles(articles: List<LibraryArticleEntity>) {
        libraryArticleDao.insertAll(articles)
    }
}
