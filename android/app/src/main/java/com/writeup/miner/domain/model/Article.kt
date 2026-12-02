package com.writeup.miner.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Article(
    val id: Long = 0,
    val title: String,
    val author: String,
    val url: String,
    val publishedDate: String,
    val fetchedAt: String,
    val tags: List<String>,
    val source: String,
    val contentPreview: String,
    val isBookmarked: Boolean = false,
    val isRead: Boolean = false
) : Parcelable {

    /**
     * Get Freedium bypass URL for Medium articles
     */
    fun getReadableUrl(mirrorEndpoint: String = "https://freedium-mirror.cfd"): String {
        return when {
            url.contains("freedium-mirror.cfd") || url.contains("freedium.cfd") -> url
            url.contains("medium.com") -> {
                val cleanUrl = url.replace("https://", "").replace("http://", "")
                val cleanEndpoint = mirrorEndpoint.removeSuffix("/")
                "$cleanEndpoint/$cleanUrl"
            }
            else -> url
        }
    }

    /**
     * Get display date (formatted)
     */
    fun getDisplayDate(): String {
        return publishedDate.take(10) // YYYY-MM-DD
    }

    /**
     * Get tags as comma-separated string
     */
    fun getTagsString(): String {
        return tags.joinToString(", ")
    }
}
