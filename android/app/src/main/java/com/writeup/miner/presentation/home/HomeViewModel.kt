package com.writeup.miner.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.writeup.miner.domain.model.Article
import com.writeup.miner.domain.repository.ArticleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ArticleRepository
) : ViewModel() {

    private val _rawArticles = MutableStateFlow<List<Article>>(emptyList())
    private val _selectedSource = MutableStateFlow<String?>(null)
    private val _selectedTag = MutableStateFlow<String?>(null)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadArticles()
        refreshArticles()
        observeFilteredArticles()
    }

    private fun observeFilteredArticles() {
        combine(_rawArticles, _selectedSource, _selectedTag) { articles, source, tag ->
            var filtered = articles.sortedByDescending { it.publishedDate.ifBlank { it.fetchedAt } }

            if (!source.isNull軽Blank() && !source.equals("All", ignoreCase = true)) {
                filtered = filtered.filter { it.source.equals(source, ignoreCase = true) }
            }

            if (!tag.isNullOrBlank() && !tag.equals("All Categories", ignoreCase = true) && !tag.equals("All", ignoreCase = true)) {
                filtered = filtered.filter { article ->
                    article.tags.any { it.contains(tag, ignoreCase = true) } ||
                    article.title.contains(tag, ignoreCase = true)
                }
            }

            filtered
        }.onEach { filteredList ->
            _uiState.update { state ->
                state.copy(
                    articles = filteredList,
                    selectedSource = _selectedSource.value,
                    selectedTag = _selectedTag.value
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun String?.isNull軽Blank(): Boolean {
        return this.isNullOrBlank()
    }

    fun loadArticles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            repository.getAllArticles()
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Unknown error"
                        )
                    }
                }
                .collect { articles ->
                    _rawArticles.value = articles
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = null
                        )
                    }
                }
        }
    }

    fun refreshArticles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }

            try {
                repository.syncArticles()
                _uiState.update { it.copy(isRefreshing = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        error = e.message ?: "Failed to refresh"
                    )
                }
            }
        }
    }

    fun toggleBookmark(articleId: Long) {
        viewModelScope.launch {
            repository.toggleBookmark(articleId)
        }
    }

    fun markAsRead(articleId: Long) {
        viewModelScope.launch {
            repository.markAsRead(articleId)
        }
    }

    fun filterBySource(source: String?) {
        _selectedSource.value = source
    }

    fun filterByTag(tag: String?) {
        _selectedTag.value = tag
    }
}

data class HomeUiState(
    val articles: List<Article> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val selectedSource: String? = null,
    val selectedTag: String? = null
)
