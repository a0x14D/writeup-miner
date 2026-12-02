package com.writeup.miner.presentation.sources

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.writeup.miner.data.local.CustomSourceManager
import com.writeup.miner.data.remote.FeedSource
import com.writeup.miner.data.remote.RssFetcher
import com.writeup.miner.domain.repository.ArticleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SourcesViewModel @Inject constructor(
    private val rssFetcher: RssFetcher,
    private val customSourceManager: CustomSourceManager,
    private val repository: ArticleRepository
) : ViewModel() {

    private val _sources = MutableStateFlow<List<FeedSource>>(emptyList())
    val sources: StateFlow<List<FeedSource>> = _sources.asStateFlow()

    init {
        loadSources()
    }

    fun loadSources() {
        _sources.value = rssFetcher.getAllSources()
    }

    fun addCustomSource(name: String, url: String, tag: String) {
        if (name.isBlank() || url.isBlank()) return
        val newSource = FeedSource(
            name = name.trim(),
            url = url.trim(),
            sourceType = "custom",
            defaultTag = if (tag.isBlank()) "security" else tag.trim().lowercase()
        )
        customSourceManager.addCustomSource(newSource)
        loadSources()

        // Sync new source in background
        viewModelScope.launch {
            try {
                repository.syncArticles()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun removeCustomSource(url: String) {
        customSourceManager.removeCustomSource(url)
        loadSources()
    }
}
