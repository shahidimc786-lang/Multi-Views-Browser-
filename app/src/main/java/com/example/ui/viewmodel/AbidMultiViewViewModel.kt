package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AbidMultiViewRepository
import com.example.data.model.BrowserPanel
import com.example.data.model.GridPreset
import com.example.data.model.GrowthContentType
import com.example.data.model.GrowthMetric
import com.example.data.model.HistoryEntry
import com.example.data.model.LinkCategory
import com.example.data.model.SavedLink
import com.example.data.model.ShortsTip
import com.example.data.model.UiState
import com.example.data.model.YouTubePreviewMeta
import com.example.data.remote.YouTubeOEmbedService
import com.example.data.util.YouTubeUrlParser
import com.google.firebase.firestore.FirebaseFirestoreException
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppDestination(val label: String) {
  DASHBOARD("Multi-View"),
  PREVIEW("Preview"),
  LIBRARY("Saved & History"),
  GROWTH("YT Growth"),
}

data class DashboardUiState(
  val currentDestination: AppDestination = AppDestination.DASHBOARD,
  val youtubeInput: String = "",
  val youtubeError: String? = null,
  val validatedYouTube: YouTubePreviewMeta? = null,
  val selectedPreset: GridPreset = GridPreset.FOUR,
  val panels: List<BrowserPanel> = createDefaultPanels(4),
  val isPreviewRunning: Boolean = false,
  val activeLivePanelIds: List<String> = emptyList(),
  val fullscreenPanelId: String? = null,
  val completedTipIds: Set<String> = emptySet(),
  val isSaving: Boolean = false,
)

private val SEED_WEBSITES =
  listOf(
    "https://en.m.wikipedia.org/wiki/Main_Page",
    "https://news.ycombinator.com",
    "https://developer.android.com",
    "https://example.com",
    "https://m.youtube.com",
    "https://archive.org",
  )

private fun createDefaultPanels(count: Int): List<BrowserPanel> =
  List(count) { idx ->
    val url = if (idx < 4) SEED_WEBSITES[idx] else ""
    val title = if (url.isNotEmpty()) YouTubeUrlParser.extractDomainLabel(url) else "Panel ${idx + 1}"
    BrowserPanel(
      index = idx + 1,
      panelId = "panel_${idx + 1}_${UUID.randomUUID().toString().take(6)}",
      url = url,
      title = title,
    )
  }

class AbidMultiViewViewModel(
  private val repository: AbidMultiViewRepository,
  private val oEmbedService: YouTubeOEmbedService,
  private val currentUserId: String,
) : ViewModel() {

  companion object {
    private const val TAG = "AbidMultiViewVM"
    private const val STOP_TIMEOUT_MILLIS = 5000L
    const val MAX_ACTIVE_WEBVIEWS = 6
    const val MAX_PANELS = 100
  }

  private val _uiState = MutableStateFlow(DashboardUiState())
  val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

  private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
  val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

  val savedLinksState: StateFlow<UiState<List<SavedLink>>> =
    repository
      .observeSavedLinks(currentUserId)
      .map<List<SavedLink>, UiState<List<SavedLink>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing savedLinks", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load saved links"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val historyState: StateFlow<UiState<List<HistoryEntry>>> =
    repository
      .observeHistory(currentUserId)
      .map<List<HistoryEntry>, UiState<List<HistoryEntry>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing history", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load history"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val growthMetricsState: StateFlow<UiState<List<GrowthMetric>>> =
    repository
      .observeGrowthMetrics(currentUserId)
      .map<List<GrowthMetric>, UiState<List<GrowthMetric>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing growthMetrics", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load YouTube growth data"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val shortsTips: List<ShortsTip> =
    listOf(
      ShortsTip(
        id = "tip_hook",
        title = "Capture Attention in 1.5 Seconds",
        category = "Hook & Retention",
        summary = "Start with immediate motion, a bold visual contrast, or an open curiosity loop before the swipe reflex triggers.",
        actionStep = "Cut any intro silence or logo bumpers; place your sharpest visual frame at 0:00.",
        impactLabel = "Swipe-Away Rate",
      ),
      ShortsTip(
        id = "tip_loop",
        title = "Engineer Seamless Watch Loops",
        category = "Rewatch Signals",
        summary = "Ending your Short on a sentence or motion that flows back into the opening frame naturally boosts average percentage viewed above 100%.",
        actionStep = "Write your last spoken phrase so it completes into your opening hook.",
        impactLabel = "Avg % Viewed",
      ),
      ShortsTip(
        id = "tip_safe_zone",
        title = "Respect Vertical 9:16 Safe Zones",
        category = "Mobile UX",
        summary = "Captions placed at the bottom 20% or right edge get covered by YouTube's title, like, and comment overlays on Android phones.",
        actionStep = "Center large, high-contrast captions in the middle-lower third away from right-side icons.",
        impactLabel = "Completion Rate",
      ),
      ShortsTip(
        id = "tip_pacing",
        title = "Pattern Interrupt Every 2–3 Seconds",
        category = "Editing Cadence",
        summary = "Subtle zoom shifts, b-roll cutaways, or on-screen callouts reset viewer attention without feeling chaotic.",
        actionStep = "Audit your timeline and ensure no static shot stays unchanged beyond 3 seconds.",
        impactLabel = "Audience Retention",
      ),
      ShortsTip(
        id = "tip_conversion",
        title = "Convert Shorts Viewers to Subscribers",
        category = "Subscriber Growth",
        summary = "Link a related long-form video via YouTube's Related Video picker and end with one clear reason to subscribe for Part 2.",
        actionStep = "Attach a Related Video in YouTube Studio and tease a series outcome.",
        impactLabel = "Subs per 1K Views",
      ),
      ShortsTip(
        id = "tip_honest",
        title = "Focus on Genuine Audience Signals",
        category = "Policy & Discovery",
        summary = "YouTube's Shorts feed promotes videos based on real viewers choosing to watch vs. swipe away—artificial replays are filtered and harm channel trust.",
        actionStep = "Track genuine Studio retention & CTR snapshots in the Growth tab after each upload.",
        impactLabel = "Long-Term Reach",
      ),
    )

  fun navigateTo(destination: AppDestination) {
    _uiState.update { it.copy(currentDestination = destination) }
  }

  fun onYouTubeInputChanged(input: String) {
    _uiState.update {
      it.copy(
        youtubeInput = input,
        youtubeError = null,
      )
    }
  }

  fun validateAndLoadYouTubeUrl() {
    val raw = _uiState.value.youtubeInput.trim()
    if (raw.isEmpty()) {
      _uiState.update { it.copy(youtubeError = "Paste a YouTube video or Shorts URL first") }
      return
    }
    val parsed = YouTubeUrlParser.parseYouTubeUrl(raw)
    if (parsed == null) {
      _uiState.update {
        it.copy(
          youtubeError = "Invalid YouTube URL. Supported: youtube.com/watch?v=..., youtu.be/..., youtube.com/shorts/..."
        )
      }
      return
    }

    val initialMeta =
      YouTubePreviewMeta(
        videoId = parsed.videoId,
        originalUrl = raw,
        normalizedWatchUrl = parsed.normalizedWatchUrl,
        embedUrl = parsed.embedUrl,
        thumbnailUrl = parsed.thumbnailUrl,
        isShorts = parsed.isShorts,
        title = if (parsed.isShorts) "YouTube Short (${parsed.videoId})" else "YouTube Video (${parsed.videoId})",
        channelName = "Loading channel details...",
        isFetchingMeta = true,
      )

    _uiState.update {
      it.copy(
        youtubeError = null,
        validatedYouTube = initialMeta,
      )
    }

    viewModelScope.launch {
      val fetched =
        runCatching { oEmbedService.fetchOEmbed(parsed.normalizedWatchUrl) }.getOrNull()
      _uiState.update { state ->
        val current = state.validatedYouTube
        if (current?.videoId != parsed.videoId) return@update state
        state.copy(
          validatedYouTube =
            current.copy(
              title = fetched?.title?.takeIf { it.isNotBlank() } ?: current.title,
              channelName = fetched?.authorName?.takeIf { it.isNotBlank() } ?: "YouTube Creator",
              thumbnailUrl = fetched?.thumbnailUrl?.takeIf { it.isNotBlank() } ?: current.thumbnailUrl,
              isFetchingMeta = false,
            )
        )
      }

      val finalMeta = _uiState.value.validatedYouTube
      if (finalMeta != null && finalMeta.videoId == parsed.videoId) {
        repository.addHistoryEntry(
          title = finalMeta.title,
          url = finalMeta.normalizedWatchUrl,
          category =
            if (finalMeta.isShorts) LinkCategory.YOUTUBE_SHORTS else LinkCategory.YOUTUBE_VIDEO,
          videoId = finalMeta.videoId,
        )
      }
    }
  }

  fun openValidatedYouTubeInPlayer() {
    val meta = _uiState.value.validatedYouTube ?: return
    _uiState.update { it.copy(currentDestination = AppDestination.PREVIEW) }
    viewModelScope.launch {
      repository.addHistoryEntry(
        title = meta.title,
        url = meta.normalizedWatchUrl,
        category = if (meta.isShorts) LinkCategory.YOUTUBE_SHORTS else LinkCategory.YOUTUBE_VIDEO,
        videoId = meta.videoId,
      )
    }
  }

  fun loadUrlIntoPanel(panelId: String, rawUrl: String) {
    val normalized = YouTubeUrlParser.normalizeWebUrl(rawUrl)
    if (normalized == null) {
      _snackbarEvents.tryEmit("Enter a valid website or YouTube URL (e.g. https://example.com)")
      return
    }
    val domainTitle = YouTubeUrlParser.extractDomainLabel(normalized)
    val ytParsed = YouTubeUrlParser.parseYouTubeUrl(normalized)

    _uiState.update { state ->
      val updatedPanels =
        state.panels.map { panel ->
          if (panel.panelId == panelId) {
            panel.copy(
              url = normalized,
              title = domainTitle,
              errorMessage = null,
              reloadNonce = panel.reloadNonce + 1,
            )
          } else {
            panel
          }
        }
      val activeIds =
        if (state.isPreviewRunning) {
          promotePanelIntoActiveWindow(state.activeLivePanelIds, panelId)
        } else {
          state.activeLivePanelIds
        }
      state.copy(panels = updatedPanels, activeLivePanelIds = activeIds)
    }

    if (_uiState.value.isPreviewRunning) {
      viewModelScope.launch {
        repository.addHistoryEntry(
          title = domainTitle,
          url = normalized,
          category =
            when {
              ytParsed?.isShorts == true -> LinkCategory.YOUTUBE_SHORTS
              ytParsed != null -> LinkCategory.YOUTUBE_VIDEO
              else -> LinkCategory.WEBSITE
            },
          videoId = ytParsed?.videoId ?: "",
        )
      }
    }
  }

  fun loadUrlIntoFirstAvailablePanel(rawUrl: String) {
    val normalized = YouTubeUrlParser.normalizeWebUrl(rawUrl) ?: return
    val currentPanels = _uiState.value.panels
    val target = currentPanels.firstOrNull { it.url.isBlank() } ?: currentPanels.firstOrNull()
    if (target != null) {
      loadUrlIntoPanel(target.panelId, normalized)
      _uiState.update { it.copy(currentDestination = AppDestination.DASHBOARD) }
      _snackbarEvents.tryEmit("Loaded into Panel #${target.index}")
    }
  }

  fun applyGridPreset(preset: GridPreset) {
    _uiState.update { state ->
      val existing = state.panels
      val newPanels =
        when {
          preset.count == existing.size -> existing
          preset.count < existing.size -> existing.take(preset.count)
          else -> {
            val additional =
              List(preset.count - existing.size) { offset ->
                val idx = existing.size + offset + 1
                BrowserPanel(
                  index = idx,
                  panelId = "panel_${idx}_${UUID.randomUUID().toString().take(6)}",
                  url = "",
                  title = "Panel $idx",
                )
              }
            existing + additional
          }
        }.mapIndexed { idx, p -> p.copy(index = idx + 1) }

      val validIds = newPanels.map { it.panelId }.toSet()
      val nextActive =
        if (state.isPreviewRunning) {
          val retained = state.activeLivePanelIds.filter { it in validIds }
          if (retained.isNotEmpty()) retained.take(MAX_ACTIVE_WEBVIEWS)
          else newPanels.filter { it.url.isNotBlank() }.take(MAX_ACTIVE_WEBVIEWS).map { it.panelId }
        } else {
          emptyList()
        }

      state.copy(
        selectedPreset = preset,
        panels = newPanels,
        activeLivePanelIds = nextActive,
      )
    }
  }

  fun addPanel() {
    val currentCount = _uiState.value.panels.size
    if (currentCount >= MAX_PANELS) {
      _snackbarEvents.tryEmit("Maximum of $MAX_PANELS panels reached")
      return
    }
    _uiState.update { state ->
      val nextIndex = state.panels.size + 1
      val newPanel =
        BrowserPanel(
          index = nextIndex,
          panelId = "panel_${nextIndex}_${UUID.randomUUID().toString().take(6)}",
          url = "",
          title = "Panel $nextIndex",
        )
      val updated = state.panels + newPanel
      val matchedPreset =
        GridPreset.entries.firstOrNull { it.count == updated.size } ?: state.selectedPreset
      state.copy(
        panels = updated,
        selectedPreset = matchedPreset,
      )
    }
  }

  fun removePanel(panelId: String) {
    _uiState.update { state ->
      if (state.panels.size <= 1) {
        _snackbarEvents.tryEmit("At least 1 panel must remain on the dashboard")
        return@update state
      }
      val filtered =
        state.panels
          .filterNot { it.panelId == panelId }
          .mapIndexed { idx, panel -> panel.copy(index = idx + 1) }
      val matchedPreset =
        GridPreset.entries.firstOrNull { it.count == filtered.size } ?: state.selectedPreset
      state.copy(
        panels = filtered,
        selectedPreset = matchedPreset,
        activeLivePanelIds = state.activeLivePanelIds.filterNot { it == panelId },
        fullscreenPanelId = if (state.fullscreenPanelId == panelId) null else state.fullscreenPanelId,
      )
    }
  }

  fun startPreview() {
    val panelsWithUrls = _uiState.value.panels.filter { it.url.isNotBlank() }
    if (panelsWithUrls.isEmpty()) {
      _snackbarEvents.tryEmit("Add at least one website URL in a panel to start preview")
      return
    }
    val initialActiveIds = panelsWithUrls.take(MAX_ACTIVE_WEBVIEWS).map { it.panelId }
    _uiState.update { state ->
      state.copy(
        isPreviewRunning = true,
        activeLivePanelIds = initialActiveIds,
        panels =
          state.panels.map { panel ->
            panel.copy(
              isLiveActive = panel.panelId in initialActiveIds,
              errorMessage = null,
            )
          },
      )
    }

    // Log unique active panel URLs to view history
    viewModelScope.launch {
      panelsWithUrls.take(6).distinctBy { it.url }.forEach { panel ->
        val ytParsed = YouTubeUrlParser.parseYouTubeUrl(panel.url)
        repository.addHistoryEntry(
          title = panel.title,
          url = panel.url,
          category =
            when {
              ytParsed?.isShorts == true -> LinkCategory.YOUTUBE_SHORTS
              ytParsed != null -> LinkCategory.YOUTUBE_VIDEO
              else -> LinkCategory.WEBSITE
            },
          videoId = ytParsed?.videoId ?: "",
        )
      }
    }
  }

  fun stopPreview() {
    _uiState.update { state ->
      state.copy(
        isPreviewRunning = false,
        activeLivePanelIds = emptyList(),
        panels =
          state.panels.map {
            it.copy(isLiveActive = false, isLoading = false, loadProgress = 0)
          },
      )
    }
    _snackbarEvents.tryEmit("All previews stopped")
  }

  fun clearAllPanels() {
    _uiState.update { state ->
      state.copy(
        isPreviewRunning = false,
        activeLivePanelIds = emptyList(),
        fullscreenPanelId = null,
        panels =
          state.panels.mapIndexed { idx, panel ->
            panel.copy(
              index = idx + 1,
              url = "",
              title = "Panel ${idx + 1}",
              isLiveActive = false,
              isLoading = false,
              loadProgress = 0,
              errorMessage = null,
            )
          },
      )
    }
    _snackbarEvents.tryEmit("Cleared all panels")
  }

  fun activatePanelLive(panelId: String) {
    _uiState.update { state ->
      val panel = state.panels.firstOrNull { it.panelId == panelId } ?: return@update state
      if (panel.url.isBlank()) {
        _snackbarEvents.tryEmit("Enter a website URL in Panel #${panel.index} first")
        return@update state
      }
      val nextActive = promotePanelIntoActiveWindow(state.activeLivePanelIds, panelId)
      state.copy(
        isPreviewRunning = true,
        activeLivePanelIds = nextActive,
        panels =
          state.panels.map {
            it.copy(isLiveActive = it.panelId in nextActive)
          },
      )
    }
  }

  fun reloadPanel(panelId: String) {
    _uiState.update { state ->
      state.copy(
        panels =
          state.panels.map { panel ->
            if (panel.panelId == panelId) {
              panel.copy(errorMessage = null, reloadNonce = panel.reloadNonce + 1)
            } else {
              panel
            }
          }
      )
    }
  }

  fun updatePanelProgress(panelId: String, progress: Int, pageTitle: String?) {
    _uiState.update { state ->
      state.copy(
        panels =
          state.panels.map { panel ->
            if (panel.panelId == panelId) {
              panel.copy(
                loadProgress = progress,
                isLoading = progress in 1..99,
                title = pageTitle?.takeIf { it.isNotBlank() }?.take(48) ?: panel.title,
              )
            } else {
              panel
            }
          }
      )
    }
  }

  fun setPanelError(panelId: String, errorMsg: String?) {
    _uiState.update { state ->
      state.copy(
        panels =
          state.panels.map { panel ->
            if (panel.panelId == panelId) {
              panel.copy(isLoading = false, errorMessage = errorMsg)
            } else {
              panel
            }
          }
      )
    }
  }

  fun setFullscreenPanel(panelId: String?) {
    if (panelId != null && _uiState.value.isPreviewRunning) {
      activatePanelLive(panelId)
    }
    _uiState.update { it.copy(fullscreenPanelId = panelId) }
  }

  fun saveWorkspaceLinks(workspaceName: String) {
    val urls = _uiState.value.panels.mapNotNull { it.url.trim().takeIf(String::isNotEmpty) }
    val yt = _uiState.value.validatedYouTube
    if (urls.isEmpty() && yt == null) {
      _snackbarEvents.tryEmit("Nothing to save yet — add a YouTube or website link first")
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isSaving = true) }
      val result =
        if (urls.isNotEmpty()) {
          val title = workspaceName.trim().ifEmpty { "Multi-View Set (${urls.size} panels)" }
          repository.saveLink(
            title = title,
            url = urls.first(),
            category = LinkCategory.WORKSPACE,
            videoId = yt?.videoId ?: "",
            panelUrls = urls,
          )
        } else {
          repository.saveLink(
            title = yt!!.title,
            url = yt.normalizedWatchUrl,
            category = if (yt.isShorts) LinkCategory.YOUTUBE_SHORTS else LinkCategory.YOUTUBE_VIDEO,
            videoId = yt.videoId,
            panelUrls = listOf(yt.normalizedWatchUrl),
          )
        }
      _uiState.update { it.copy(isSaving = false) }
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("Saved to cloud library")
      } else {
        _snackbarEvents.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Failed to save links")
      }
    }
  }

  fun saveValidatedYouTubeLink() {
    val yt = _uiState.value.validatedYouTube ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(isSaving = true) }
      val result =
        repository.saveLink(
          title = yt.title,
          url = yt.normalizedWatchUrl,
          category = if (yt.isShorts) LinkCategory.YOUTUBE_SHORTS else LinkCategory.YOUTUBE_VIDEO,
          videoId = yt.videoId,
          panelUrls = listOf(yt.normalizedWatchUrl),
        )
      _uiState.update { it.copy(isSaving = false) }
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("YouTube link saved")
      } else {
        _snackbarEvents.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Save failed")
      }
    }
  }

  fun saveQuickLink(title: String, url: String) {
    val yt = YouTubeUrlParser.parseYouTubeUrl(url)
    val category =
      when {
        yt?.isShorts == true -> LinkCategory.YOUTUBE_SHORTS
        yt != null -> LinkCategory.YOUTUBE_VIDEO
        else -> LinkCategory.WEBSITE
      }
    viewModelScope.launch {
      _uiState.update { it.copy(isSaving = true) }
      val result =
        repository.saveLink(
          title = title,
          url = url,
          category = category,
          videoId = yt?.videoId ?: "",
          panelUrls = listOf(url),
        )
      _uiState.update { it.copy(isSaving = false) }
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("Saved to cloud library")
      } else {
        _snackbarEvents.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Save failed")
      }
    }
  }

  fun deleteSavedLink(linkId: String) {
    viewModelScope.launch {
      val result = repository.deleteSavedLink(linkId)
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("Removed saved link")
      } else {
        _snackbarEvents.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Delete failed")
      }
    }
  }

  fun restoreSavedLink(link: SavedLink) {
    val category = LinkCategory.fromRaw(link.linkType)
    if (category == LinkCategory.WORKSPACE && link.panelUrls.isNotEmpty()) {
      val targetCount = link.panelUrls.size.coerceIn(1, MAX_PANELS)
      val matchedPreset =
        GridPreset.entries.firstOrNull { it.count >= targetCount } ?: GridPreset.HUNDRED
      val restoredPanels =
        List(matchedPreset.count) { idx ->
          val url = link.panelUrls.getOrNull(idx) ?: ""
          BrowserPanel(
            index = idx + 1,
            panelId = "panel_${idx + 1}_${UUID.randomUUID().toString().take(6)}",
            url = url,
            title = if (url.isNotEmpty()) YouTubeUrlParser.extractDomainLabel(url) else "Panel ${idx + 1}",
          )
        }
      _uiState.update {
        it.copy(
          selectedPreset = matchedPreset,
          panels = restoredPanels,
          isPreviewRunning = false,
          activeLivePanelIds = emptyList(),
          currentDestination = AppDestination.DASHBOARD,
        )
      }
      _snackbarEvents.tryEmit("Restored ${link.panelUrls.size} panel links")
    } else if (category == LinkCategory.YOUTUBE_VIDEO || category == LinkCategory.YOUTUBE_SHORTS) {
      _uiState.update {
        it.copy(
          youtubeInput = link.url,
          currentDestination = AppDestination.PREVIEW,
        )
      }
      validateAndLoadYouTubeUrl()
    } else {
      loadUrlIntoFirstAvailablePanel(link.url)
    }
  }

  fun openHistoryEntry(entry: HistoryEntry) {
    val category = LinkCategory.fromRaw(entry.entryType)
    if (category == LinkCategory.YOUTUBE_VIDEO || category == LinkCategory.YOUTUBE_SHORTS) {
      _uiState.update {
        it.copy(
          youtubeInput = entry.url,
          currentDestination = AppDestination.PREVIEW,
        )
      }
      validateAndLoadYouTubeUrl()
    } else {
      loadUrlIntoFirstAvailablePanel(entry.url)
    }
  }

  fun deleteHistoryEntry(historyId: String) {
    viewModelScope.launch {
      val res = repository.deleteHistoryEntry(historyId)
      if (res.isFailure) {
        _snackbarEvents.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Could not delete entry")
      }
    }
  }

  fun clearAllHistory(entries: List<HistoryEntry>) {
    if (entries.isEmpty()) return
    viewModelScope.launch {
      val res = repository.clearAllHistory(entries)
      if (res.isSuccess) {
        _snackbarEvents.tryEmit("History cleared")
      } else {
        _snackbarEvents.tryEmit(res.exceptionOrNull()?.localizedMessage ?: "Failed to clear history")
      }
    }
  }

  fun logGrowthMetric(
    label: String,
    videoUrl: String,
    contentType: GrowthContentType,
    genuineViews: Long,
    subscribers: Long,
    likesCount: Long,
    ctrPercent: Double,
    avgViewDurationSec: Long,
    notes: String,
  ) {
    val parsed = YouTubeUrlParser.parseYouTubeUrl(videoUrl)
    viewModelScope.launch {
      _uiState.update { it.copy(isSaving = true) }
      val resolvedLabel =
        if (label.isNotBlank()) label
        else if (parsed != null) {
          runCatching { oEmbedService.fetchOEmbed(parsed.normalizedWatchUrl).title }
            .getOrNull()
            ?.takeIf { it.isNotBlank() } ?: "Video ${parsed.videoId}"
        } else {
          "Channel Snapshot"
        }
      val result =
        repository.addGrowthMetric(
          label = resolvedLabel,
          videoUrl = parsed?.normalizedWatchUrl ?: videoUrl.trim(),
          videoId = parsed?.videoId ?: "",
          contentType = contentType,
          genuineViews = genuineViews,
          subscribers = subscribers,
          likesCount = likesCount,
          ctrPercent = ctrPercent,
          avgViewDurationSec = avgViewDurationSec,
          notes = notes,
        )
      _uiState.update { it.copy(isSaving = false) }
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("Growth snapshot logged")
      } else {
        _snackbarEvents.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Failed to log snapshot")
      }
    }
  }

  fun updateGrowthMetric(
    metricId: String,
    genuineViews: Long,
    subscribers: Long,
    likesCount: Long,
    ctrPercent: Double,
    avgViewDurationSec: Long,
    notes: String,
  ) {
    viewModelScope.launch {
      val result =
        repository.updateGrowthMetric(
          metricId = metricId,
          genuineViews = genuineViews,
          subscribers = subscribers,
          likesCount = likesCount,
          ctrPercent = ctrPercent,
          avgViewDurationSec = avgViewDurationSec,
          notes = notes,
        )
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("Metrics updated")
      } else {
        _snackbarEvents.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Update failed")
      }
    }
  }

  fun deleteGrowthMetric(metricId: String) {
    viewModelScope.launch {
      val result = repository.deleteGrowthMetric(metricId)
      if (result.isSuccess) {
        _snackbarEvents.tryEmit("Snapshot removed")
      } else {
        _snackbarEvents.tryEmit(result.exceptionOrNull()?.localizedMessage ?: "Delete failed")
      }
    }
  }

  fun toggleTipCompleted(tipId: String) {
    _uiState.update { state ->
      val next =
        if (tipId in state.completedTipIds) state.completedTipIds - tipId
        else state.completedTipIds + tipId
      state.copy(completedTipIds = next)
    }
  }

  private fun promotePanelIntoActiveWindow(current: List<String>, panelId: String): List<String> {
    val without = current.filterNot { it == panelId }
    val appended = without + panelId
    return if (appended.size > MAX_ACTIVE_WEBVIEWS) {
      appended.takeLast(MAX_ACTIVE_WEBVIEWS)
    } else {
      appended
    }
  }
}
