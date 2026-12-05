package com.example.data

enum class ThemeMode {
    DARK,
    LIGHT,
    SYSTEM,
}

data class PortalBookmark(
    val id: String,
    val title: String,
    val url: String,
    val isPinned: Boolean = false,
)

data class StreamChannel(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val streamUrl: String,
    val durationLabel: String,
    val qualityLabel: String,
    val isCustom: Boolean = false,
    val isLocalUri: Boolean = false,
)

object OmniTvDefaults {
    const val DEFAULT_PORTAL_URL = "https://omnitv.ai.studio/"

    val defaultBookmarks = listOf(
        PortalBookmark(
            id = "omnitv_main",
            title = "OmniTV Studio",
            url = DEFAULT_PORTAL_URL,
            isPinned = true,
        ),
    )

    fun normalizeUrl(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val candidate = if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            trimmed
        } else {
            "https://$trimmed"
        }
        val uri = android.net.Uri.parse(candidate)
        val host = uri.host
        return if (!host.isNullOrBlank() && host.contains(".")) candidate else null
    }
}
