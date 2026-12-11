package com.example.data.util

import java.net.URI

data class ParsedYouTubeUrl(
  val videoId: String,
  val normalizedWatchUrl: String,
  val embedUrl: String,
  val thumbnailUrl: String,
  val isShorts: Boolean,
)

object YouTubeUrlParser {

  private val VIDEO_ID_REGEX = Regex("^[a-zA-Z0-9_-]{11}$")
  private val ALLOWED_WEB_SCHEMES = setOf("http", "https")
  private val HOST_REGEX = Regex("^[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$")

  fun parseYouTubeUrl(rawInput: String): ParsedYouTubeUrl? {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) return null

    // Support direct 11-char ID paste? Only accept full valid URLs for strict validation,
    // adding https:// if the user pasted e.g. youtube.com/shorts/... or youtu.be/...
    val candidate =
      if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
        trimmed
      } else if (trimmed.contains("youtube.", ignoreCase = true) || trimmed.contains("youtu.be", ignoreCase = true)) {
        "https://$trimmed"
      } else {
        return null
      }

    val uri = runCatching { URI(candidate) }.getOrNull() ?: return null
    val scheme = uri.scheme?.lowercase() ?: return null
    if (scheme !in ALLOWED_WEB_SCHEMES) return null

    val host = uri.host?.lowercase()?.removePrefix("www.")?.removePrefix("m.") ?: return null
    val pathSegments = (uri.path ?: "").split("/").filter { it.isNotBlank() }

    var videoId: String? = null
    var isShorts = false

    when (host) {
      "youtu.be" -> {
        videoId = pathSegments.firstOrNull()
      }
      "youtube.com",
      "youtube-nocookie.com",
      "music.youtube.com" -> {
        when {
          pathSegments.firstOrNull() == "shorts" && pathSegments.size >= 2 -> {
            videoId = pathSegments[1]
            isShorts = true
          }
          pathSegments.firstOrNull() == "embed" && pathSegments.size >= 2 -> {
            videoId = pathSegments[1]
          }
          pathSegments.firstOrNull() == "live" && pathSegments.size >= 2 -> {
            videoId = pathSegments[1]
          }
          pathSegments.firstOrNull() == "v" && pathSegments.size >= 2 -> {
            videoId = pathSegments[1]
          }
          else -> {
            val queryParams = parseQueryParams(uri.rawQuery)
            videoId = queryParams["v"]
          }
        }
      }
      else -> return null
    }

    val cleanId = videoId?.trim() ?: return null
    if (!VIDEO_ID_REGEX.matches(cleanId)) return null

    val watchUrl =
      if (isShorts) {
        "https://www.youtube.com/shorts/$cleanId"
      } else {
        "https://www.youtube.com/watch?v=$cleanId"
      }

    return ParsedYouTubeUrl(
      videoId = cleanId,
      normalizedWatchUrl = watchUrl,
      embedUrl = "https://www.youtube-nocookie.com/embed/$cleanId?rel=0&modestbranding=1&playsinline=1",
      thumbnailUrl = "https://i.ytimg.com/vi/$cleanId/hqdefault.jpg",
      isShorts = isShorts,
    )
  }

  fun normalizeWebUrl(rawInput: String): String? {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty() || trimmed.length > 1000) return null

    val lower = trimmed.lowercase()
    if (
      lower.startsWith("javascript:") ||
        lower.startsWith("file:") ||
        lower.startsWith("data:") ||
        lower.startsWith("intent:") ||
        lower.startsWith("content:")
    ) {
      return null
    }

    val withScheme =
      if (lower.startsWith("http://") || lower.startsWith("https://")) {
        trimmed
      } else {
        "https://$trimmed"
      }

    val uri = runCatching { URI(withScheme) }.getOrNull() ?: return null
    val scheme = uri.scheme?.lowercase() ?: return null
    if (scheme !in ALLOWED_WEB_SCHEMES) return null
    val host = uri.host ?: return null
    if (!HOST_REGEX.matches(host) && host != "localhost") return null

    return uri.toASCIIString()
  }

  fun extractDomainLabel(url: String): String {
    val normalized = normalizeWebUrl(url) ?: return url.take(32)
    val host = runCatching { URI(normalized).host }.getOrNull() ?: return url.take(32)
    return host.removePrefix("www.")
  }

  private fun parseQueryParams(rawQuery: String?): Map<String, String> {
    if (rawQuery.isNullOrBlank()) return emptyMap()
    return rawQuery
      .split("&")
      .mapNotNull { pair ->
        val idx = pair.indexOf('=')
        if (idx <= 0) null
        else pair.substring(0, idx) to pair.substring(idx + 1)
      }
      .toMap()
  }
}
