package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class LinkCategory(val label: String) {
  YOUTUBE_VIDEO("YouTube Video"),
  YOUTUBE_SHORTS("YouTube Shorts"),
  WEBSITE("Website"),
  WORKSPACE("Workspace"),
  ;

  companion object {
    fun fromRaw(raw: String): LinkCategory =
      entries.firstOrNull { it.name == raw } ?: WEBSITE
  }
}

enum class GrowthContentType(val label: String) {
  SHORTS("Shorts"),
  VIDEO("Video"),
  CHANNEL("Channel"),
  ;

  companion object {
    fun fromRaw(raw: String): GrowthContentType =
      entries.firstOrNull { it.name == raw } ?: SHORTS
  }
}

enum class GridPreset(val count: Int, val label: String) {
  ONE(1, "1"),
  TWO(2, "2"),
  FOUR(4, "4"),
  NINE(9, "9"),
  SIXTEEN(16, "16"),
  TWENTY_FIVE(25, "25"),
  HUNDRED(100, "100"),
}

@Keep
@IgnoreExtraProperties
data class SavedLink(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val url: String = "",
  val linkType: String = LinkCategory.WEBSITE.name,
  val videoId: String = "",
  val panelUrls: List<String> = emptyList(),
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class HistoryEntry(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val url: String = "",
  val entryType: String = LinkCategory.WEBSITE.name,
  val videoId: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class GrowthMetric(
  @DocumentId val id: String = "",
  val userId: String = "",
  val label: String = "",
  val videoUrl: String = "",
  val videoId: String = "",
  val contentType: String = GrowthContentType.SHORTS.name,
  val genuineViews: Long = 0L,
  val subscribers: Long = 0L,
  val likesCount: Long = 0L,
  val ctrPercent: Double = 0.0,
  val avgViewDurationSec: Long = 0L,
  val notes: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class BrowserPanel(
  val index: Int,
  val panelId: String,
  val url: String,
  val title: String,
  val isLiveActive: Boolean = false,
  val isLoading: Boolean = false,
  val loadProgress: Int = 0,
  val errorMessage: String? = null,
  val reloadNonce: Int = 0,
)

data class YouTubePreviewMeta(
  val videoId: String,
  val originalUrl: String,
  val normalizedWatchUrl: String,
  val embedUrl: String,
  val thumbnailUrl: String,
  val isShorts: Boolean,
  val title: String,
  val channelName: String,
  val isFetchingMeta: Boolean = false,
)

data class ShortsTip(
  val id: String,
  val title: String,
  val category: String,
  val summary: String,
  val actionStep: String,
  val impactLabel: String,
)

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>

  data class Success<T>(val data: T) : UiState<T>

  data class Error(val message: String) : UiState<Nothing>
}
