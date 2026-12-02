package com.writeup.miner.domain.repository

import com.writeup.miner.domain.model.Article
import kotlinx.coroutines.flow.Flow

interface ArticleRepository {
    fun getAllArticles(): Flow<List<Article>>
    fun getBookmarkedArticles(): Flow<List<Article>>
    fun searchArticles(query: String): Flow<List<Article>>
    suspend fun searchLiveArticles(query: String)
    suspend fun getArticleById(articleId: Long): Article?
    suspend fun syncArticles()
    suspend fun toggleBookmark(articleId: Long)
    suspend fun markAsRead(articleId: Long)
}
