package com.writeup.miner.data.remote

import android.os.Build
import android.text.Html
import android.util.Xml
import com.writeup.miner.data.local.CustomSourceManager
import com.writeup.miner.data.local.entity.ArticleEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

data class FeedSource(
    val name: String,
    val url: String,
    val sourceType: String,
    val defaultTag: String
)

@Singleton
class RssFetcher @Inject constructor(
    private val customSourceManager: CustomSourceManager
) {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    val builtInSources = listOf(
        // Medium Hacking & Pentesting Tags
        FeedSource("Medium Bug Bounty", "https://medium.com/feed/tag/bug-bounty", "medium", "bug-bounty"),
        FeedSource("Medium XSS", "https://medium.com/feed/tag/xss", "medium", "xss"),
        FeedSource("Medium CTF", "https://medium.com/feed/tag/ctf", "medium", "ctf"),
        FeedSource("Medium Hacking", "https://medium.com/feed/tag/hacking", "medium", "hacking"),
        FeedSource("Medium Pentesting", "https://medium.com/feed/tag/pentesting", "medium", "pentesting"),
        FeedSource("Medium Red Team", "https://medium.com/feed/tag/red-team", "medium", "red-team"),
        FeedSource("Medium Malware", "https://medium.com/feed/tag/malware", "medium", "malware"),
        FeedSource("Medium Reverse Engineering", "https://medium.com/feed/tag/reverse-engineering", "medium", "reverse-engineering"),
        FeedSource("Medium Active Directory", "https://medium.com/feed/tag/active-directory", "medium", "active-directory"),
        FeedSource("Medium Cloud Security", "https://medium.com/feed/tag/cloud-security", "medium", "cloud-security"),
        FeedSource("Medium API Security", "https://medium.com/feed/tag/api-security", "medium", "api-security"),
        FeedSource("Medium Cybersecurity", "https://medium.com/feed/tag/cybersecurity", "medium", "cybersecurity"),

        // Top Security Blogs & Portals
        FeedSource("PortSwigger Research", "https://portswigger.net/research/rss", "portswigger", "web-security"),
        FeedSource("The Hacker News", "https://feeds.feedburner.com/TheHackersNews", "hacker-news", "cybersecurity"),
        FeedSource("HackRead", "https://www.hackread.com/feed/", "hackread", "hacking"),
        FeedSource("BleepingComputer", "https://www.bleepingcomputer.com/feed/", "bleepingcomputer", "vulnerability"),
        FeedSource("Krebs on Security", "https://krebsonsecurity.com/feed/", "krebs", "cybersecurity"),
        FeedSource("Reddit NetSec", "https://www.reddit.com/r/netsec/.rss", "reddit", "netsec"),
        FeedSource("Reddit BugBounty", "https://www.reddit.com/r/bugbounty/.rss", "reddit", "bug-bounty")
    )

    fun getAllSources(): List<FeedSource> {
        return builtInSources + customSourceManager.getCustomSources()
    }

    suspend fun fetchAllFeeds(): List<ArticleEntity> = withContext(Dispatchers.IO) {
        val articles = mutableListOf<ArticleEntity>()
        val seenUrls = mutableSetOf<String>()
        val allSources = getAllSources()

        for (source in allSources) {
            try {
                val feedArticles = fetchFeed(source)
                for (article in feedArticles) {
                    if (seenUrls.add(article.url)) {
                        articles.add(article)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        articles
    }

    suspend fun fetchFeedByKeyword(query: String): List<ArticleEntity> = withContext(Dispatchers.IO) {
        val sanitizedQuery = query.trim().lowercase().replace(Regex("[^a-z0-9-]+"), "-")
        if (sanitizedQuery.isBlank()) return@withContext emptyList()
        val searchSource = FeedSource(
            name = "Search: $query",
            url = "https://medium.com/feed/tag/$sanitizedQuery",
            sourceType = "medium",
            defaultTag = sanitizedQuery
        )
        try {
            fetchFeed(searchSource)
        } catch (e: Exception) {
            emptyList()
        }
    }

    private suspend fun fetchFeed(source: FeedSource): List<ArticleEntity> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(source.url)
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@withContext emptyList()
            val xmlString = response.body?.string() ?: return@withContext emptyList()
            parseRssXml(xmlString, source)
        }
    }

    private fun parseRssXml(xmlString: String, source: FeedSource): List<ArticleEntity> {
        val articles = mutableListOf<ArticleEntity>()
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            setInput(StringReader(xmlString))
        }

        var eventType = parser.eventType
        var currentTitle = ""
        var currentLink = ""
        var currentAuthor = ""
        var currentPubDate = ""
        var currentContent = ""
        val currentTags = mutableListOf<String>()
        var insideItem = false
        val now = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        while (eventType != XmlPullParser.END_DOCUMENT) {
            val tagName = parser.name
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    if (tagName.equals("item", ignoreCase = true) || tagName.equals("entry", ignoreCase = true)) {
                        insideItem = true
                        currentTitle = ""
                        currentLink = ""
                        currentAuthor = source.name
                        currentPubDate = now
                        currentContent = ""
                        currentTags.clear()
                        currentTags.add(source.defaultTag)
                    } else if (insideItem) {
                        when (tagName.lowercase()) {
                            "title" -> currentTitle = cleanText(parser.nextText())
                            "link" -> {
                                val href = parser.getAttributeValue(null, "href")
                                if (!href.isNullOrBlank()) {
                                    currentLink = href.trim()
                                } else {
                                    currentLink = parser.nextText().trim()
                                }
                            }
                            "dc:creator", "creator", "author" -> {
                                val authorText = cleanText(parser.nextText())
                                if (authorText.isNotBlank()) currentAuthor = authorText
                            }
                            "pubdate", "published", "updated" -> currentPubDate = parsePubDate(parser.nextText().trim())
                            "category" -> {
                                val tag = cleanText(parser.nextText()).lowercase().trim()
                                if (tag.isNotBlank()) currentTags.add(tag)
                            }
                            "description", "content:encoded", "summary" -> {
                                if (currentContent.isBlank()) {
                                    currentContent = cleanText(parser.nextText())
                                }
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (tagName.equals("item", ignoreCase = true) || tagName.equals("entry", ignoreCase = true)) {
                        insideItem = false
                        if (currentTitle.isNotBlank() && currentLink.isNotBlank()) {
                            val cleanPreview = currentContent
                                .replace("Continue reading on Medium »", "")
                                .replace("Continue reading on Medium...", "")
                                .trim()

                            articles.add(
                                ArticleEntity.create(
                                    title = currentTitle,
                                    author = if (currentAuthor.isBlank()) source.name else currentAuthor,
                                    url = currentLink,
                                    publishedDate = currentPubDate,
                                    fetchedAt = now,
                                    tags = currentTags.distinct().joinToString(","),
                                    source = source.sourceType,
                                    contentPreview = cleanPreview.take(300)
                                )
                            )
                        }
                    }
                }
            }
            eventType = parser.next()
        }

        return articles
    }

    private fun cleanText(rawText: String): String {
        if (rawText.isBlank()) return ""
        val withoutCdata = rawText.replace("<![CDATA[", "").replace("]]>", "").trim()
        val plainText = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Html.fromHtml(withoutCdata, Html.FROM_HTML_MODE_LEGACY).toString()
        } else {
            @Suppress("DEPRECATION")
            Html.fromHtml(withoutCdata).toString()
        }
        return plainText
            .replace("\uFFFC", "")
            .replace("\uFFFD", "")
            .replace("￼", "")
            .replace(Regex("<[^>]*>"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun parsePubDate(pubDateStr: String): String {
        return try {
            val inputFormat = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.ENGLISH)
            val date = inputFormat.parse(pubDateStr)
            if (date != null) {
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(date)
            } else {
                pubDateStr.take(19)
            }
        } catch (e: Exception) {
            pubDateStr.take(19)
        }
    }
}
