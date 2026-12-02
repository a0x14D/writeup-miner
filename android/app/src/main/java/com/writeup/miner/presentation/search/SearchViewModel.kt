package com.writeup.miner.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.writeup.miner.domain.model.Article
import com.writeup.miner.domain.repository.ArticleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: ArticleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val searchQuery = MutableStateFlow("")

    init {
        searchQuery
            .debounce(300)
            .distinctUntilChanged()
            .onEach { query ->
                if (query.isBlank()) {
                    _uiState.update { it.copy(results = emptyList(), isLoading = false) }
                } else {
                    _uiState.update { it.copy(isLoading = true) }
                    // Trigger live fetch for new topic/keyword
                    viewModelScope.launch {
                        try {
                            repository.searchLiveArticles(query)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }
            .flatMapLatest { query ->
                if (query.isBlank()) {
                    flowOf(emptyList())
                } else {
                    repository.searchArticles(query)
                }
            }
            .catch { e ->
                _uiState.update {
                    it.copy(
                        results = emptyList(),
                        isLoading = false,
                        error = e.message
                    )
                }
            }
            .onEach { results ->
                _uiState.update {
                    it.copy(
                        results = results,
                        isLoading = false,
                        error = null
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    fun search(query: String) {
        searchQuery.value = query
    }

    fun toggleBookmark(articleId: Long) {
        viewModelScope.launch {
            repository.toggleBookmark(articleId)
        }
    }
}

data class SearchUiState(
    val results: List<Article> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
