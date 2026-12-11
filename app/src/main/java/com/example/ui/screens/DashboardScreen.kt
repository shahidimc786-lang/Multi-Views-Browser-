package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.BrowserPanel
import com.example.data.model.GridPreset
import com.example.ui.components.GenuineViewDisclosureBanner
import com.example.ui.components.MultiViewPanelCard
import com.example.ui.components.SafePanelWebView
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AbidMultiViewViewModel
import com.example.ui.viewmodel.DashboardUiState

@Composable
fun DashboardScreen(
  state: DashboardUiState,
  onYouTubeInputChange: (String) -> Unit,
  onValidateYouTube: () -> Unit,
  onOpenYouTubePlayer: () -> Unit,
  onSaveYouTubeLink: () -> Unit,
  onLoadUrlToPanel: (String, String) -> Unit,
  onPresetSelected: (GridPreset) -> Unit,
  onAddPanel: () -> Unit,
  onRemovePanel: (String) -> Unit,
  onStartPreview: () -> Unit,
  onStopPreview: () -> Unit,
  onClearAll: () -> Unit,
  onSaveWorkspace: (String) -> Unit,
  onViewHistory: () -> Unit,
  onActivatePanelLive: (String) -> Unit,
  onReloadPanel: (String) -> Unit,
  onFullscreenPanel: (String?) -> Unit,
  onPanelProgress: (String, Int, String?) -> Unit,
  onPanelError: (String, String?) -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  var showSaveDialog by remember { mutableStateOf(false) }
  var showClearConfirm by remember { mutableStateOf(false) }
  var workspaceNameDraft by remember { mutableStateOf("") }

  val activeSet = remember(state.activeLivePanelIds) { state.activeLivePanelIds.toSet() }
  val fullscreenPanel =
    remember(state.fullscreenPanelId, state.panels) {
      state.panels.firstOrNull { it.panelId == state.fullscreenPanelId }
    }

  BoxWithConstraints(modifier = modifier.fillMaxSize().background(ObsidianBlack)) {
    val maxWidthDp = maxWidth
    val columns =
      when {
        state.panels.size == 1 -> 1
        state.panels.size == 2 -> if (maxWidthDp >= 600.dp) 2 else 1
        state.panels.size <= 4 -> 2
        state.panels.size <= 9 -> if (maxWidthDp >= 840.dp) 3 else 2
        maxWidthDp >= 840.dp -> 5
        maxWidthDp >= 600.dp -> 4
        else -> 3
      }
    val compactMode = columns >= 3
    val panelHeight =
      when {
        state.panels.size == 1 -> 380.dp
        columns == 2 -> 240.dp
        else -> 195.dp
      }

    LazyVerticalGrid(
      columns = GridCells.Fixed(columns),
      contentPadding = PaddingValues(14.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize().testTag("multi_view_grid"),
    ) {
      // 1. YouTube Link Input & Validation Card
      item(span = { GridItemSpan(maxLineSpan) }) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .background(CarbonCard)
              .border(
                1.dp,
                Brush.horizontalGradient(
                  listOf(ElectricBlue.copy(alpha = 0.55f), NeonPurple.copy(alpha = 0.55f))
                ),
                RoundedCornerShape(18.dp),
              )
              .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "YouTube & Shorts Link Validator",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
            Text(
              text = "YT / Shorts",
              style = MaterialTheme.typography.labelSmall,
              color = CyanGlow,
            )
          }

          OutlinedTextField(
            value = state.youtubeInput,
            onValueChange = onYouTubeInputChange,
            placeholder = {
              Text(
                "Paste YouTube Video or Shorts URL...",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
              )
            },
            leadingIcon = {
              Icon(Icons.Default.Link, contentDescription = null, tint = CyanGlow)
            },
            trailingIcon = {
              if (state.youtubeInput.isNotEmpty()) {
                IconButton(onClick = { onYouTubeInputChange("") }) {
                  Icon(Icons.Default.Close, contentDescription = "Clear URL", tint = TextSecondary)
                }
              }
            },
            singleLine = true,
            isError = state.youtubeError != null,
            keyboardOptions =
              KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
            keyboardActions =
              KeyboardActions(
                onDone = {
                  focusManager.clearFocus()
                  onValidateYouTube()
                }
              ),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricBlue,
                unfocusedBorderColor = CarbonStroke,
                focusedContainerColor = ObsidianBlack,
                unfocusedContainerColor = ObsidianBlack,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                cursorColor = CyanGlow,
              ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("youtube_url_input"),
          )

          if (state.youtubeError != null) {
            Text(
              text = state.youtubeError,
              style = MaterialTheme.typography.bodySmall,
              color = CrimsonAlert,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = {
                focusManager.clearFocus()
                onValidateYouTube()
              },
              colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("validate_youtube_button"),
            ) {
              Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Validate & Preview")
            }

            if (state.validatedYouTube != null) {
              OutlinedButton(
                onClick = onOpenYouTubePlayer,
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonPurple),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp).testTag("open_video_preview_button"),
              ) {
                Icon(Icons.Default.PlayCircle, contentDescription = null, tint = PurpleSoft, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Player", color = TextPrimary)
              }
            }
          }

          // Validated Video Thumbnail Preview Card
          AnimatedVisibility(
            visible = state.validatedYouTube != null,
            enter = fadeIn(),
            exit = fadeOut(),
          ) {
            val yt = state.validatedYouTube
            if (yt != null) {
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CarbonElevated)
                    .border(1.dp, CarbonStroke, RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenYouTubePlayer)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier =
                    Modifier.size(width = 106.dp, height = 64.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(ObsidianBlack),
                  contentAlignment = Alignment.Center,
                ) {
                  AsyncImage(
                    model = yt.thumbnailUrl,
                    contentDescription = yt.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                  Box(
                    modifier =
                      Modifier.align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (yt.isShorts) NeonPurple else ElectricBlue)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                  ) {
                    Text(
                      text = if (yt.isShorts) "SHORTS" else "VIDEO",
                      style = MaterialTheme.typography.labelSmall,
                      color = TextPrimary,
                    )
                  }
                }

                Spacer(Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = yt.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Spacer(Modifier.height(2.dp))
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    if (yt.isFetchingMeta) {
                      CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        color = CyanGlow,
                        strokeWidth = 1.5.dp,
                      )
                      Spacer(Modifier.width(6.dp))
                    }
                    Text(
                      text = yt.channelName,
                      style = MaterialTheme.typography.bodySmall,
                      color = TextSecondary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }

                IconButton(
                  onClick = onSaveYouTubeLink,
                  modifier = Modifier.testTag("save_yt_link_button"),
                ) {
                  Icon(
                    Icons.Default.BookmarkAdd,
                    contentDescription = "Save YouTube link",
                    tint = CyanGlow,
                  )
                }
              }
            }
          }
        }
      }

      // 2. Dashboard Controls Bar
      item(span = { GridItemSpan(maxLineSpan) }) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .background(CarbonCard)
              .border(1.dp, CarbonStroke, RoundedCornerShape(18.dp))
              .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = onStartPreview,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = if (state.isPreviewRunning) EmeraldPulse else ElectricBlue
                ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("start_preview_button"),
            ) {
              Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(4.dp))
              Text(if (state.isPreviewRunning) "Active" else "Start Preview", maxLines = 1)
            }

            Button(
              onClick = onStopPreview,
              enabled = state.isPreviewRunning,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = CrimsonAlert.copy(alpha = 0.85f),
                  disabledContainerColor = CarbonElevated,
                ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f).height(48.dp).testTag("stop_preview_button"),
            ) {
              Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(4.dp))
              Text("Stop Preview", maxLines = 1)
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = { showClearConfirm = true },
              border = androidx.compose.foundation.BorderStroke(1.dp, CarbonStroke),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 8.dp),
              modifier = Modifier.weight(1f).height(44.dp).testTag("clear_all_button"),
            ) {
              Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Clear All", color = TextPrimary, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }

            OutlinedButton(
              onClick = {
                workspaceNameDraft = "Workspace (${state.panels.count { it.url.isNotBlank() }} panels)"
                showSaveDialog = true
              },
              border = androidx.compose.foundation.BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.6f)),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 8.dp),
              modifier = Modifier.weight(1f).height(44.dp).testTag("save_links_button"),
            ) {
              Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("Save Links", color = TextPrimary, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }

            OutlinedButton(
              onClick = onViewHistory,
              border = androidx.compose.foundation.BorderStroke(1.dp, NeonPurple.copy(alpha = 0.6f)),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 8.dp),
              modifier = Modifier.weight(1f).height(44.dp).testTag("view_history_button"),
            ) {
              Icon(Icons.Default.History, contentDescription = null, tint = PurpleSoft, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text("History", color = TextPrimary, style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
          }

          // Grid Presets (1, 2, 4, 9, 16, 25, 100) + Add Panel
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Panels (${state.panels.size})",
              style = MaterialTheme.typography.titleSmall,
              color = TextPrimary,
            )
            Text(
              text =
                if (state.panels.size > AbidMultiViewViewModel.MAX_ACTIVE_WEBVIEWS)
                  "Mobile Opt: ${state.activeLivePanelIds.size}/${AbidMultiViewViewModel.MAX_ACTIVE_WEBVIEWS} live"
                else "${state.activeLivePanelIds.size} live",
              style = MaterialTheme.typography.labelSmall,
              color = CyanGlow,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            GridPreset.entries.forEach { preset ->
              val selected = state.panels.size == preset.count
              FilterChip(
                selected = selected,
                onClick = { onPresetSelected(preset) },
                label = {
                  Text(
                    text = "${preset.label}x",
                    style = MaterialTheme.typography.labelMedium,
                  )
                },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ElectricBlue,
                    selectedLabelColor = TextPrimary,
                    containerColor = CarbonElevated,
                    labelColor = TextSecondary,
                  ),
                border =
                  FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = CarbonStroke,
                    selectedBorderColor = CyanGlow,
                  ),
                modifier = Modifier.testTag("preset_${preset.label}_chip"),
              )
            }

            FilterChip(
              selected = false,
              onClick = onAddPanel,
              leadingIcon = {
                Icon(Icons.Default.Add, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(16.dp))
              },
              label = { Text("Add", style = MaterialTheme.typography.labelMedium) },
              colors =
                FilterChipDefaults.filterChipColors(
                  containerColor = NeonPurple.copy(alpha = 0.22f),
                  labelColor = TextPrimary,
                ),
              border =
                FilterChipDefaults.filterChipBorder(
                  enabled = true,
                  selected = false,
                  borderColor = NeonPurple.copy(alpha = 0.6f),
                ),
              modifier = Modifier.testTag("add_panel_button"),
            )
          }
        }
      }

      // 3. Multi-View Panels Grid
      items(
        items = state.panels,
        key = { it.panelId },
      ) { panel: BrowserPanel ->
        MultiViewPanelCard(
          panel = panel,
          isPreviewRunning = state.isPreviewRunning,
          isActiveLive = panel.panelId in activeSet,
          compactMode = compactMode,
          onUrlSubmitted = { raw -> onLoadUrlToPanel(panel.panelId, raw) },
          onActivateLive = { onActivatePanelLive(panel.panelId) },
          onReload = { onReloadPanel(panel.panelId) },
          onFullscreen = { onFullscreenPanel(panel.panelId) },
          onRemove = { onRemovePanel(panel.panelId) },
          onProgressChanged = { progress, title -> onPanelProgress(panel.panelId, progress, title) },
          onErrorReceived = { err -> onPanelError(panel.panelId, err) },
          modifier = Modifier.fillMaxWidth().height(panelHeight),
        )
      }

      // 4. Honest Transparency Notice Footer
      item(span = { GridItemSpan(maxLineSpan) }) {
        GenuineViewDisclosureBanner(modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
      }
    }
  }

  // Save Workspace Dialog
  if (showSaveDialog) {
    AlertDialog(
      onDismissRequest = { showSaveDialog = false },
      containerColor = CarbonCard,
      title = { Text("Save Multi-View Links", color = TextPrimary) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Save your current active panel URLs to your cloud library for one-tap restoration.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
          OutlinedTextField(
            value = workspaceNameDraft,
            onValueChange = { workspaceNameDraft = it },
            label = { Text("Preset Name") },
            singleLine = true,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricBlue,
                unfocusedBorderColor = CarbonStroke,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            showSaveDialog = false
            onSaveWorkspace(workspaceNameDraft)
          },
          colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showSaveDialog = false }) {
          Text("Cancel", color = TextSecondary)
        }
      },
    )
  }

  // Clear All Confirmation Dialog
  if (showClearConfirm) {
    AlertDialog(
      onDismissRequest = { showClearConfirm = false },
      containerColor = CarbonCard,
      title = { Text("Clear All Panels?", color = TextPrimary) },
      text = {
        Text(
          "This will stop all active previews and clear URLs from all panels.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showClearConfirm = false
            onClearAll()
          },
          colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert),
        ) {
          Text("Clear All")
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearConfirm = false }) {
          Text("Cancel", color = TextSecondary)
        }
      },
    )
  }

  // Fullscreen Panel Modal
  if (fullscreenPanel != null) {
    Dialog(
      onDismissRequest = { onFullscreenPanel(null) },
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      BackHandler { onFullscreenPanel(null) }
      Column(
        modifier =
          Modifier.fillMaxSize()
            .background(ObsidianBlack)
            .padding(12.dp)
      ) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(CarbonCard)
              .border(1.dp, CarbonStroke, RoundedCornerShape(14.dp))
              .padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Panel #${fullscreenPanel.index} • ${fullscreenPanel.title}",
              style = MaterialTheme.typography.titleSmall,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = fullscreenPanel.url.ifBlank { "No URL loaded" },
              style = MaterialTheme.typography.labelSmall,
              color = CyanGlow,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          IconButton(onClick = { onReloadPanel(fullscreenPanel.panelId) }) {
            Icon(Icons.Default.Refresh, contentDescription = "Reload", tint = CyanGlow)
          }
          IconButton(onClick = { onFullscreenPanel(null) }) {
            Icon(Icons.Default.Close, contentDescription = "Exit fullscreen", tint = TextPrimary)
          }
        }

        Spacer(Modifier.height(10.dp))

        Box(
          modifier =
            Modifier.fillMaxSize()
              .clip(RoundedCornerShape(16.dp))
              .border(1.dp, ElectricBlue.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
              .background(ObsidianBlack),
          contentAlignment = Alignment.Center,
        ) {
          if (fullscreenPanel.url.isBlank()) {
            Text("Enter a URL in this panel from the dashboard.", color = TextMuted)
          } else {
            SafePanelWebView(
              url = fullscreenPanel.url,
              reloadNonce = fullscreenPanel.reloadNonce,
              onProgressChanged = { p, t -> onPanelProgress(fullscreenPanel.panelId, p, t) },
              onErrorReceived = { e -> onPanelError(fullscreenPanel.panelId, e) },
              modifier = Modifier.fillMaxSize(),
            )
          }
        }
      }
    }
  }
}
