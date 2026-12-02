package com.writeup.miner.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.writeup.miner.domain.model.Article
import com.writeup.miner.domain.repository.ArticleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ArticleDetailViewModel @Inject constructor(
    private val repository: ArticleRepository
) : ViewModel() {

    private val _article = MutableStateFlow<Article?>(null)
    val article: StateFlow<Article?> = _article.asStateFlow()

    fun loadArticle(articleId: Long) {
        viewModelScope.launch {
            val article = repository.getArticleById(articleId)
            _article.value = article
        }
    }

    fun toggleBookmark(articleId: Long) {
        viewModelScope.launch {
            repository.toggleBookmark(articleId)
            loadArticle(articleId)
        }
    }

    fun markAsRead(articleId: Long) {
        viewModelScope.launch {
            repository.markAsRead(articleId)
        }
    }
}
