package com.rightsquest.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rightsquest.app.data.local.entity.LibraryArticleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryArticleDao {
    @Query("SELECT * FROM library_articles ORDER BY titleEn ASC")
    fun observeAll(): Flow<List<LibraryArticleEntity>>

    @Query("SELECT * FROM library_articles WHERE category = :category ORDER BY titleEn ASC")
    fun observeByCategory(category: String): Flow<List<LibraryArticleEntity>>

    @Query("SELECT * FROM library_articles WHERE isBookmarked = 1 ORDER BY titleEn ASC")
    fun observeBookmarked(): Flow<List<LibraryArticleEntity>>

    @Query("UPDATE library_articles SET isBookmarked = :isBookmarked WHERE articleId = :articleId")
    suspend fun updateBookmarkStatus(articleId: String, isBookmarked: Boolean)

    @Query(
        """
        SELECT * FROM library_articles
        WHERE titleEn LIKE '%' || :query || '%'
           OR titleTa LIKE '%' || :query || '%'
        ORDER BY titleEn ASC
        """,
    )
    fun search(query: String): Flow<List<LibraryArticleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(articles: List<LibraryArticleEntity>)
}
