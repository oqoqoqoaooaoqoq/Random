package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.omniTvDataStore: DataStore<Preferences> by preferencesDataStore(name = "omnitv_prefs")

data class StoredPreferences(
    val homePortalUrl: String = OmniTvDefaults.DEFAULT_PORTAL_URL,
    val desktopMode: Boolean = false,
    val compactChrome: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val bookmarks: List<PortalBookmark> = OmniTvDefaults.defaultBookmarks,
    val customStreams: List<StreamChannel> = emptyList(),
)

class OmniTvPreferences(private val context: Context) {

    private object Keys {
        val HOME_PORTAL_URL = stringPreferencesKey("home_portal_url")
        val DESKTOP_MODE = booleanPreferencesKey("desktop_mode")
        val COMPACT_CHROME = booleanPreferencesKey("compact_chrome")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val BOOKMARKS_JSON = stringPreferencesKey("bookmarks_json")
        val CUSTOM_STREAMS_JSON = stringPreferencesKey("custom_streams_json")
    }

    val preferencesFlow: Flow<StoredPreferences> = context.omniTvDataStore.data.map { prefs ->
        val homeUrl = prefs[Keys.HOME_PORTAL_URL] ?: OmniTvDefaults.DEFAULT_PORTAL_URL
        val desktopMode = prefs[Keys.DESKTOP_MODE] ?: false
        val compactChrome = prefs[Keys.COMPACT_CHROME] ?: false
        val themeMode = prefs[Keys.THEME_MODE]?.let {
            runCatching { ThemeMode.valueOf(it) }.getOrNull()
        } ?: ThemeMode.DARK
        val bookmarks = prefs[Keys.BOOKMARKS_JSON]?.let(::decodeBookmarks)
            ?: OmniTvDefaults.defaultBookmarks
        val customStreams = prefs[Keys.CUSTOM_STREAMS_JSON]?.let(::decodeStreams)
            ?: emptyList()

        StoredPreferences(
            homePortalUrl = homeUrl,
            desktopMode = desktopMode,
            compactChrome = compactChrome,
            themeMode = themeMode,
            bookmarks = bookmarks,
            customStreams = customStreams,
        )
    }

    suspend fun setHomePortalUrl(url: String) {
        context.omniTvDataStore.edit { it[Keys.HOME_PORTAL_URL] = url }
    }

    suspend fun setDesktopMode(enabled: Boolean) {
        context.omniTvDataStore.edit { it[Keys.DESKTOP_MODE] = enabled }
    }

    suspend fun setCompactChrome(enabled: Boolean) {
        context.omniTvDataStore.edit { it[Keys.COMPACT_CHROME] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.omniTvDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun saveBookmarks(bookmarks: List<PortalBookmark>) {
        context.omniTvDataStore.edit { it[Keys.BOOKMARKS_JSON] = encodeBookmarks(bookmarks) }
    }

    suspend fun saveCustomStreams(streams: List<StreamChannel>) {
        context.omniTvDataStore.edit { it[Keys.CUSTOM_STREAMS_JSON] = encodeStreams(streams) }
    }

    private fun encodeBookmarks(bookmarks: List<PortalBookmark>): String {
        val array = JSONArray()
        bookmarks.forEach { b ->
            array.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("title", b.title)
                    put("url", b.url)
                    put("isPinned", b.isPinned)
                }
            )
        }
        return array.toString()
    }

    private fun decodeBookmarks(json: String): List<PortalBookmark> {
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        PortalBookmark(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            url = obj.getString("url"),
                            isPinned = obj.optBoolean("isPinned", false),
                        )
                    )
                }
            }.ifEmpty { OmniTvDefaults.defaultBookmarks }
        }.getOrElse { OmniTvDefaults.defaultBookmarks }
    }

    private fun encodeStreams(streams: List<StreamChannel>): String {
        val array = JSONArray()
        streams.forEach { s ->
            array.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("title", s.title)
                    put("category", s.category)
                    put("description", s.description)
                    put("streamUrl", s.streamUrl)
                    put("durationLabel", s.durationLabel)
                    put("qualityLabel", s.qualityLabel)
                    put("isCustom", s.isCustom)
                    put("isLocalUri", s.isLocalUri)
                }
            )
        }
        return array.toString()
    }

    private fun decodeStreams(json: String): List<StreamChannel> {
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        StreamChannel(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            category = obj.optString("category", "Custom Feed"),
                            description = obj.optString("description", ""),
                            streamUrl = obj.getString("streamUrl"),
                            durationLabel = obj.optString("durationLabel", "LIVE"),
                            qualityLabel = obj.optString("qualityLabel", "STREAM"),
                            isCustom = obj.optBoolean("isCustom", true),
                            isLocalUri = obj.optBoolean("isLocalUri", false),
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }
}
