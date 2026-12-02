package com.writeup.miner.data.local.dao

import androidx.room.*
import com.writeup.miner.data.local.entity.ArticleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {

    @Query("SELECT * FROM articles ORDER BY publishedDate DESC")
    fun getAllArticles(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE id = :articleId")
    suspend fun getArticleById(articleId: Long): ArticleEntity?

    @Query("SELECT * FROM articles WHERE isBookmarked = 1 ORDER BY publishedDate DESC")
    fun getBookmarkedArticles(): Flow<List<ArticleEntity>>

    @Query("""
        SELECT * FROM articles
        WHERE title LIKE '%' || :query || '%'
        OR author LIKE '%' || :query || '%'
        OR tags LIKE '%' || :query || '%'
        ORDER BY publishedDate DESC
    """)
    fun searchArticles(query: String): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE source = :source ORDER BY publishedDate DESC")
    fun getArticlesBySource(source: String): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE author = :author ORDER BY publishedDate DESC")
    fun getArticlesByAuthor(author: String): Flow<List<ArticleEntity>>

    @Query("SELECT DISTINCT author FROM articles ORDER BY author ASC")
    fun getAllAuthors(): Flow<List<String>>

    @Query("SELECT DISTINCT source FROM articles ORDER BY source ASC")
    fun getAllSources(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticle(article: ArticleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticles(articles: List<ArticleEntity>)

    @Update
    suspend fun updateArticle(article: ArticleEntity)

    @Query("UPDATE articles SET isBookmarked = :isBookmarked WHERE id = :articleId")
    suspend fun updateBookmarkStatus(articleId: Long, isBookmarked: Boolean)

    @Query("UPDATE articles SET isRead = :isRead WHERE id = :articleId")
    suspend fun updateReadStatus(articleId: Long, isRead: Boolean)

    @Delete
    suspend fun deleteArticle(article: ArticleEntity)

    @Query("DELETE FROM articles")
    suspend fun deleteAllArticles()

    @Query("SELECT COUNT(*) FROM articles")
    suspend fun getArticleCount(): Int
}
