package com.writeup.miner.presentation.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.writeup.miner.data.local.dao.ArticleDao
import com.writeup.miner.domain.repository.ArticleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val directOpenInApp: Boolean = true,
    val paywallBypassEnabled: Boolean = true,
    val autoSyncOnLaunch: Boolean = true,
    val totalArticlesCount: Int = 0,
    val freediumEndpoint: String = "https://freedium-mirror.cfd",
    val isClearing: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val articleDao: ArticleDao,
    private val repository: ArticleRepository
) : ViewModel() {

    private val prefs = context.getSharedPreferences("writeup_settings_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        val directOpen = prefs.getBoolean("direct_open_in_app", true)
        val paywallBypass = prefs.getBoolean("paywall_bypass_enabled", true)
        val autoSync = prefs.getBoolean("auto_sync_on_launch", true)
        val endpoint = prefs.getString("freedium_endpoint", "https://freedium-mirror.cfd") ?: "https://freedium-mirror.cfd"

        viewModelScope.launch {
            val count = try { articleDao.getArticleCount() } catch (e: Exception) { 0 }
            _uiState.update {
                it.copy(
                    directOpenInApp = directOpen,
                    paywallBypassEnabled = paywallBypass,
                    autoSyncOnLaunch = autoSync,
                    totalArticlesCount = count,
                    freediumEndpoint = endpoint
                )
            }
        }
    }

    fun setDirectOpenInApp(enabled: Boolean) {
        prefs.edit().putBoolean("direct_open_in_app", enabled).apply()
        _uiState.update { it.copy(directOpenInApp = enabled) }
    }

    fun setPaywallBypassEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("paywall_bypass_enabled", enabled).apply()
        _uiState.update { it.copy(paywallBypassEnabled = enabled) }
    }

    fun setAutoSyncOnLaunch(enabled: Boolean) {
        prefs.edit().putBoolean("auto_sync_on_launch", enabled).apply()
        _uiState.update { it.copy(autoSyncOnLaunch = enabled) }
    }

    fun setFreediumEndpoint(endpoint: String) {
        val cleanEndpoint = endpoint.trim().removeSuffix("/")
        prefs.edit().putString("freedium_endpoint", cleanEndpoint).apply()
        _uiState.update { it.copy(freediumEndpoint = cleanEndpoint) }
    }

    fun clearArticleCache() {
        viewModelScope.launch {
            _uiState.update { it.copy(isClearing = true) }
            try {
                articleDao.deleteAllArticles()
                repository.syncArticles()
                val count = articleDao.getArticleCount()
                _uiState.update { it.copy(totalArticlesCount = count, isClearing = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isClearing = false) }
            }
        }
    }
}
