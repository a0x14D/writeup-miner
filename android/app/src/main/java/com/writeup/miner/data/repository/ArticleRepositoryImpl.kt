package com.writeup.miner.data.repository

import com.writeup.miner.data.local.dao.ArticleDao
import com.writeup.miner.data.remote.RssFetcher
import com.writeup.miner.data.remote.SampleArticles
import com.writeup.miner.domain.model.Article
import com.writeup.miner.domain.repository.ArticleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ArticleRepositoryImpl @Inject constructor(
    private val articleDao: ArticleDao,
    private val rssFetcher: RssFetcher
) : ArticleRepository {

    override fun getAllArticles(): Flow<List<Article>> {
        return articleDao.getAllArticles().map { entities ->
            entities.map { it.toArticle() }
        }
    }

    override fun getBookmarkedArticles(): Flow<List<Article>> {
        return articleDao.getBookmarkedArticles().map { entities ->
            entities.map { it.toArticle() }
        }
    }

    override fun searchArticles(query: String): Flow<List<Article>> {
        return articleDao.searchArticles(query).map { entities ->
            entities.map { it.toArticle() }
        }
    }

    override suspend fun searchLiveArticles(query: String) {
        try {
            val live = rssFetcher.fetchFeedByKeyword(query)
            if (live.isNotEmpty()) {
                articleDao.insertArticles(live)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun getArticleById(articleId: Long): Article? {
        return articleDao.getArticleById(articleId)?.toArticle()
    }

    override suspend fun syncArticles() {
        // Seed initial offline sample writeups if database is empty
        if (articleDao.getArticleCount() == 0) {
            articleDao.insertArticles(SampleArticles.getInitialArticles())
        }

        // Fetch live RSS writeups from Medium tags & security sources
        try {
            val liveArticles = rssFetcher.fetchAllFeeds()
            if (liveArticles.isNotEmpty()) {
                articleDao.insertArticles(liveArticles)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun toggleBookmark(articleId: Long) {
        val article = articleDao.getArticleById(articleId)
        article?.let {
            articleDao.updateBookmarkStatus(articleId, !it.isBookmarked)
        }
    }

    override suspend fun markAsRead(articleId: Long) {
        articleDao.updateReadStatus(articleId, true)
    }
}
