package com.writeup.miner.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.writeup.miner.domain.model.Article

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey
    val id: Long = 0,
    val title: String,
    val author: String,
    val url: String,
    val publishedDate: String,
    val fetchedAt: String,
    val tags: String, // Stored as comma-separated
    val source: String,
    val contentPreview: String,
    val isBookmarked: Boolean = false,
    val isRead: Boolean = false
) {
    fun toArticle(): Article {
        return Article(
            id = id,
            title = title,
            author = author,
            url = url,
            publishedDate = publishedDate,
            fetchedAt = fetchedAt,
            tags = tags.split(",").map { it.trim() }.filter { it.isNotBlank() },
            source = source,
            contentPreview = contentPreview,
            isBookmarked = isBookmarked,
            isRead = isRead
        )
    }

    companion object {
        fun generateId(url: String): Long {
            val hash = url.trim().lowercase().hashCode().toLong()
            return if (hash == Long.MIN_VALUE) 1L else if (hash < 0) -hash else if (hash == 0L) 1L else hash
        }

        fun create(
            title: String,
            author: String,
            url: String,
            publishedDate: String,
            fetchedAt: String,
            tags: String,
            source: String,
            contentPreview: String,
            isBookmarked: Boolean = false,
            isRead: Boolean = false
        ): ArticleEntity {
            return ArticleEntity(
                id = generateId(url),
                title = title,
                author = author,
                url = url,
                publishedDate = publishedDate,
                fetchedAt = fetchedAt,
                tags = tags,
                source = source,
                contentPreview = contentPreview,
                isBookmarked = isBookmarked,
                isRead = isRead
            )
        }

        fun fromArticle(article: Article): ArticleEntity {
            return ArticleEntity(
                id = if (article.id != 0L) article.id else generateId(article.url),
                title = article.title,
                author = article.author,
                url = article.url,
                publishedDate = article.publishedDate,
                fetchedAt = article.fetchedAt,
                tags = article.tags.joinToString(","),
                source = article.source,
                contentPreview = article.contentPreview,
                isBookmarked = article.isBookmarked,
                isRead = article.isRead
            )
        }
    }
}
