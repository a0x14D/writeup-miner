package com.writeup.miner.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.writeup.miner.data.remote.FeedSource
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CustomSourceManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences("custom_sources_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val KEY_CUSTOM_SOURCES = "custom_sources_list"

    fun getCustomSources(): List<FeedSource> {
        val json = prefs.getString(KEY_CUSTOM_SOURCES, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<FeedSource>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addCustomSource(source: FeedSource) {
        val current = getCustomSources().toMutableList()
        current.removeAll { it.url.equals(source.url, ignoreCase = true) }
        current.add(source)
        prefs.edit().putString(KEY_CUSTOM_SOURCES, gson.toJson(current)).apply()
    }

    fun removeCustomSource(url: String) {
        val current = getCustomSources().toMutableList()
        current.removeAll { it.url.equals(url, ignoreCase = true) }
        prefs.edit().putString(KEY_CUSTOM_SOURCES, gson.toJson(current)).apply()
    }
}
