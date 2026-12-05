package com.example.ui

import android.app.Application
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebStorage
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.OmniTvDefaults
import com.example.data.OmniTvPreferences
import com.example.data.PortalBookmark
import com.example.data.StreamCatalog
import com.example.data.StreamChannel
import com.example.data.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class PortalWebState(
    val currentUrl: String = OmniTvDefaults.DEFAULT_PORTAL_URL,
    val pageTitle: String = "OmniTV",
    val isLoading: Boolean = true,
    val progress: Float = 0.1f,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val hasError: Boolean = false,
    val errorDescription: String? = null,
    val reloadNonce: Int = 0,
    val immersiveMode: Boolean = false,
)

data class OmniTvUiState(
    val homePortalUrl: String = OmniTvDefaults.DEFAULT_PORTAL_URL,
    val portal: PortalWebState = PortalWebState(),
    val desktopMode: Boolean = false,
    val compactChrome: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val bookmarks: List<PortalBookmark> = OmniTvDefaults.defaultBookmarks,
    val customStreams: List<StreamChannel> = emptyList(),
    val featuredStreams: List<StreamChannel> = StreamCatalog.featuredChannels,
    val selectedStream: StreamChannel = StreamCatalog.featuredChannels.first(),
    val playerError: String? = null,
    val isPreferencesLoaded: Boolean = false,
) {
    val allStreams: List<StreamChannel>
        get() = customStreams + featuredStreams
}

class OmniTvViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = OmniTvPreferences(application.applicationContext)

    private val _uiState = MutableStateFlow(OmniTvUiState())
    val uiState: StateFlow<OmniTvUiState> = _uiState.asStateFlow()

    private var initialUrlApplied = false

    init {
        viewModelScope.launch {
            preferences.preferencesFlow.collect { stored ->
                _uiState.update { state ->
                    val shouldApplyHome = !initialUrlApplied
                    initialUrlApplied = true
                    state.copy(
                        homePortalUrl = stored.homePortalUrl,
                        portal = if (shouldApplyHome) {
                            state.portal.copy(currentUrl = stored.homePortalUrl)
                        } else {
                            state.portal
                        },
                        desktopMode = stored.desktopMode,
                        compactChrome = stored.compactChrome,
                        themeMode = stored.themeMode,
                        bookmarks = stored.bookmarks,
                        customStreams = stored.customStreams,
                        isPreferencesLoaded = true,
                    )
                }
            }
        }
    }

    fun loadPortalUrl(url: String) {
        _uiState.update { state ->
            state.copy(
                portal = state.portal.copy(
                    currentUrl = url,
                    isLoading = true,
                    hasError = false,
                    errorDescription = null,
                    reloadNonce = state.portal.reloadNonce + 1,
                )
            )
        }
    }

    fun retryPortal() {
        _uiState.update { state ->
            state.copy(
                portal = state.portal.copy(
                    isLoading = true,
                    hasError = false,
                    errorDescription = null,
                    reloadNonce = state.portal.reloadNonce + 1,
                )
            )
        }
    }

    fun onWebPageStarted(url: String?) {
        _uiState.update { state ->
            state.copy(
                portal = state.portal.copy(
                    currentUrl = url ?: state.portal.currentUrl,
                    isLoading = true,
                    hasError = false,
                    errorDescription = null,
                )
            )
        }
    }

    fun onWebProgressChanged(progressPercent: Int) {
        _uiState.update { state ->
            state.copy(
                portal = state.portal.copy(
                    progress = (progressPercent / 100f).coerceIn(0.05f, 1f),
                    isLoading = progressPercent < 100,
                )
            )
        }
    }

    fun onWebTitleReceived(title: String?) {
        if (!title.isNullOrBlank()) {
            _uiState.update { state ->
                state.copy(portal = state.portal.copy(pageTitle = title))
            }
        }
    }

    fun onWebPageFinished(url: String?, canGoBack: Boolean, canGoForward: Boolean) {
        _uiState.update { state ->
            state.copy(
                portal = state.portal.copy(
                    currentUrl = url ?: state.portal.currentUrl,
                    isLoading = false,
                    progress = 1f,
                    canGoBack = canGoBack,
                    canGoForward = canGoForward,
                )
            )
        }
    }

    fun onWebError(description: String?) {
        _uiState.update { state ->
            state.copy(
                portal = state.portal.copy(
                    isLoading = false,
                    hasError = true,
                    errorDescription = description ?: "Network error",
                )
            )
        }
    }

    fun updateNavigationCapabilities(canGoBack: Boolean, canGoForward: Boolean) {
        _uiState.update { state ->
            state.copy(
                portal = state.portal.copy(
                    canGoBack = canGoBack,
                    canGoForward = canGoForward,
                )
            )
        }
    }

    fun toggleImmersivePortal() {
        _uiState.update { state ->
            state.copy(
                portal = state.portal.copy(immersiveMode = !state.portal.immersiveMode)
            )
        }
    }

    fun setDesktopMode(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setDesktopMode(enabled)
        }
    }

    fun setCompactChrome(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setCompactChrome(enabled)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferences.setThemeMode(mode)
        }
    }

    fun setHomePortalUrl(url: String) {
        viewModelScope.launch {
            preferences.setHomePortalUrl(url)
        }
    }

    fun bookmarkCurrentPage() {
        val portal = _uiState.value.portal
        addBookmark(
            title = portal.pageTitle.ifBlank { "OmniTV Portal" },
            url = portal.currentUrl,
        )
    }

    fun addBookmark(title: String, url: String) {
        val current = _uiState.value.bookmarks
        if (current.any { it.url.equals(url, ignoreCase = true) }) return
        val updated = current + PortalBookmark(
            id = UUID.randomUUID().toString(),
            title = title.trim().ifEmpty { url },
            url = url,
            isPinned = false,
        )
        viewModelScope.launch {
            preferences.saveBookmarks(updated)
        }
    }

    fun removeBookmark(id: String) {
        val updated = _uiState.value.bookmarks.filterNot { it.id == id && !it.isPinned }
        viewModelScope.launch {
            preferences.saveBookmarks(updated)
        }
    }

    fun selectStream(channel: StreamChannel) {
        _uiState.update { state ->
            state.copy(
                selectedStream = channel,
                playerError = null,
            )
        }
    }

    fun addCustomStream(title: String, url: String) {
        val stream = StreamChannel(
            id = UUID.randomUUID().toString(),
            title = title.trim().ifEmpty { "Custom Broadcast" },
            category = "Custom Feed",
            description = url,
            streamUrl = url,
            durationLabel = "LIVE",
            qualityLabel = if (url.contains(".m3u8", ignoreCase = true)) "HLS" else "STREAM",
            isCustom = true,
            isLocalUri = false,
        )
        val updated = listOf(stream) + _uiState.value.customStreams
        _uiState.update { it.copy(selectedStream = stream, playerError = null) }
        viewModelScope.launch {
            preferences.saveCustomStreams(updated)
        }
    }

    fun playLocalVideo(uri: Uri, displayName: String?) {
        val channel = StreamChannel(
            id = "local_${System.currentTimeMillis()}",
            title = displayName ?: "Device Video",
            category = "Local Media",
            description = "Selected from device media library",
            streamUrl = uri.toString(),
            durationLabel = "LOCAL",
            qualityLabel = "DEVICE",
            isCustom = true,
            isLocalUri = true,
        )
        _uiState.update { it.copy(selectedStream = channel, playerError = null) }
    }

    fun removeCustomStream(id: String) {
        val updated = _uiState.value.customStreams.filterNot { it.id == id }
        viewModelScope.launch {
            preferences.saveCustomStreams(updated)
        }
    }

    fun setPlayerError(message: String?) {
        _uiState.update { it.copy(playerError = message) }
    }

    fun clearWebData() {
        runCatching {
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
            WebStorage.getInstance().deleteAllData()
        }
        retryPortal()
    }
}
