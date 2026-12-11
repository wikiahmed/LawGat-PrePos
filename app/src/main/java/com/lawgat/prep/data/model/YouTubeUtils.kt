package com.lawgat.prep.data.model

import android.net.Uri

/**
 * Utility helpers for parsing YouTube regular, share, shorts, embed, live,
 * and unlisted video URLs or raw 11-character video IDs without requiring any API key.
 */
object YouTubeUtils {

    private val RAW_ID_REGEX = Regex("^[a-zA-Z0-9_-]{11}$")
    private val PATH_ID_REGEX = Regex("([a-zA-Z0-9_-]{11})")

    /**
     * Extracts the 11-character YouTube video ID from any supported URL format or raw ID:
     * - https://www.youtube.com/watch?v=VIDEO_ID
     * - https://youtu.be/VIDEO_ID?si=...
     * - https://youtube.com/shorts/VIDEO_ID
     * - https://www.youtube.com/embed/VIDEO_ID
     * - https://www.youtube.com/live/VIDEO_ID
     * - Raw VIDEO_ID (e.g. M7lc1UVf-VE)
     */
    fun extractVideoId(urlOrId: String): String? {
        val trimmed = urlOrId.trim()
        if (trimmed.isEmpty()) return null

        if (RAW_ID_REGEX.matches(trimmed)) {
            return trimmed
        }

        val normalized = if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            "https://$trimmed"
        } else {
            trimmed
        }

        return try {
            val uri = Uri.parse(normalized)
            val host = (uri.host ?: "").lowercase()
            if (!host.contains("youtube.com") && !host.contains("youtu.be") && !host.contains("youtube-nocookie.com")) {
                return null
            }

            // 1. Check ?v= parameter (standard & mobile watch URLs, including unlisted shares)
            uri.getQueryParameter("v")?.let { vParam ->
                val clean = vParam.trim()
                if (RAW_ID_REGEX.matches(clean)) return clean
            }

            val segments = uri.pathSegments ?: emptyList()
            if (segments.isEmpty()) return null

            // 2. youtu.be/<id>
            if (host.contains("youtu.be")) {
                val first = segments.firstOrNull()?.trim().orEmpty()
                if (RAW_ID_REGEX.matches(first)) return first
            }

            // 3. /embed/<id>, /shorts/<id>, /live/<id>, /v/<id>
            val prefixIndex = segments.indexOfFirst {
                it.equals("embed", ignoreCase = true) ||
                    it.equals("shorts", ignoreCase = true) ||
                    it.equals("live", ignoreCase = true) ||
                    it.equals("v", ignoreCase = true)
            }
            if (prefixIndex != -1 && prefixIndex + 1 < segments.size) {
                val candidate = segments[prefixIndex + 1].trim()
                if (RAW_ID_REGEX.matches(candidate)) return candidate
            }

            // Fallback match on last segment if valid 11-char ID
            val last = segments.lastOrNull()?.trim().orEmpty()
            PATH_ID_REGEX.find(last)?.groupValues?.getOrNull(1)?.takeIf { RAW_ID_REGEX.matches(it) }
        } catch (_: Exception) {
            null
        }
    }

    fun isValidYouTubeInput(urlOrId: String): Boolean = extractVideoId(urlOrId) != null

    fun getEmbedUrl(urlOrId: String): String? {
        val id = extractVideoId(urlOrId) ?: return null
        return "https://www.youtube.com/embed/$id?playsinline=1&rel=0&modestbranding=1&enablejsapi=1"
    }

    fun getWatchUrl(urlOrId: String): String? {
        val id = extractVideoId(urlOrId) ?: return null
        return "https://www.youtube.com/watch?v=$id"
    }
}
