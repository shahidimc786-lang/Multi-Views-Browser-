package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.HistoryEntry
import com.example.data.model.LinkCategory
import com.example.data.model.SavedLink
import com.example.data.model.UiState
import com.example.data.util.YouTubeUrlParser
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun LibraryScreen(
  savedLinksState: UiState<List<SavedLink>>,
  historyState: UiState<List<HistoryEntry>>,
  initialSubTab: Int,
  onRestoreSavedLink: (SavedLink) -> Unit,
  onDeleteSavedLink: (String) -> Unit,
  onSaveQuickLink: (title: String, url: String) -> Unit,
  onOpenHistoryEntry: (HistoryEntry) -> Unit,
  onDeleteHistoryEntry: (String) -> Unit,
  onClearAllHistory: (List<HistoryEntry>) -> Unit,
  onBackToDashboard: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackToDashboard)

  var selectedTab by remember { mutableIntStateOf(initialSubTab) }
  LaunchedEffect(initialSubTab) { selectedTab = initialSubTab }

  var searchQuery by remember { mutableStateOf("") }
  var showAddQuickDialog by remember { mutableStateOf(false) }
  var quickTitle by remember { mutableStateOf("") }
  var quickUrl by remember { mutableStateOf("") }
  var quickError by remember { mutableStateOf<String?>(null) }

  Column(modifier = modifier.fillMaxSize().background(ObsidianBlack)) {
    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = CarbonCard,
      contentColor = TextPrimary,
      indicator = { tabPositions ->
        SecondaryIndicator(
          modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
          color = if (selectedTab == 0) ElectricBlue else PurpleSoft,
        )
      },
    ) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        text = { Text("Saved Links") },
        icon = { Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.testTag("saved_links_tab"),
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = { Text("View History") },
        icon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.testTag("view_history_tab"),
      )
    }

    // Search + Action Bar
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Filter links...", style = MaterialTheme.typography.bodySmall, color = TextMuted) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
        singleLine = true,
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ElectricBlue,
            unfocusedBorderColor = CarbonStroke,
            focusedContainerColor = CarbonCard,
            unfocusedContainerColor = CarbonCard,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
          ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1f),
      )

      if (selectedTab == 0) {
        Button(
          onClick = {
            quickTitle = ""
            quickUrl = ""
            quickError = null
            showAddQuickDialog = true
          },
          colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(52.dp).testTag("add_quick_link_button"),
        ) {
          Icon(Icons.Default.AddLink, contentDescription = "Save link", modifier = Modifier.size(20.dp))
        }
      } else {
        val entries = (historyState as? UiState.Success)?.data ?: emptyList()
        Button(
          onClick = { onClearAllHistory(entries) },
          enabled = entries.isNotEmpty(),
          colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert.copy(alpha = 0.85f)),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(52.dp).testTag("clear_history_button"),
        ) {
          Icon(Icons.Default.DeleteSweep, contentDescription = "Clear history", modifier = Modifier.size(20.dp))
        }
      }
    }

    if (selectedTab == 0) {
      SavedLinksList(
        state = savedLinksState,
        query = searchQuery,
        onRestore = onRestoreSavedLink,
        onDelete = onDeleteSavedLink,
      )
    } else {
      HistoryEntriesList(
        state = historyState,
        query = searchQuery,
        onOpen = onOpenHistoryEntry,
        onDelete = onDeleteHistoryEntry,
      )
    }
  }

  if (showAddQuickDialog) {
    AlertDialog(
      onDismissRequest = { showAddQuickDialog = false },
      containerColor = CarbonCard,
      title = { Text("Save Quick Link", color = TextPrimary) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = quickTitle,
            onValueChange = { quickTitle = it },
            label = { Text("Title") },
            singleLine = true,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricBlue,
                unfocusedBorderColor = CarbonStroke,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
          )
          OutlinedTextField(
            value = quickUrl,
            onValueChange = {
              quickUrl = it
              quickError = null
            },
            label = { Text("Website or YouTube URL") },
            singleLine = true,
            isError = quickError != null,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricBlue,
                unfocusedBorderColor = CarbonStroke,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
              ),
          )
          if (quickError != null) {
            Text(text = quickError ?: "", style = MaterialTheme.typography.bodySmall, color = CrimsonAlert)
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val normalized = YouTubeUrlParser.normalizeWebUrl(quickUrl)
            if (normalized == null) {
              quickError = "Enter a valid URL (e.g. https://youtube.com/...)"
              return@Button
            }
            val title = quickTitle.trim().ifEmpty { YouTubeUrlParser.extractDomainLabel(normalized) }
            showAddQuickDialog = false
            onSaveQuickLink(title, normalized)
          },
          colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddQuickDialog = false }) {
          Text("Cancel", color = TextSecondary)
        }
      },
    )
  }
}

@Composable
private fun SavedLinksList(
  state: UiState<List<SavedLink>>,
  query: String,
  onRestore: (SavedLink) -> Unit,
  onDelete: (String) -> Unit,
) {
  when (state) {
    is UiState.Loading -> {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = CyanGlow)
      }
    }
    is UiState.Error -> {
      Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(text = state.message, style = MaterialTheme.typography.bodyMedium, color = CrimsonAlert)
      }
    }
    is UiState.Success -> {
      val filtered =
        remember(state.data, query) {
          val q = query.trim().lowercase()
          if (q.isEmpty()) state.data
          else state.data.filter { it.title.lowercase().contains(q) || it.url.lowercase().contains(q) }
        }
      if (filtered.isEmpty()) {
        EmptyLibraryState(
          icon = Icons.Default.Bookmark,
          title = "No Saved Links Yet",
          subtitle = "Tap 'Save Links' on the Multi-View dashboard or '+' above to bookmark workspaces and videos.",
        )
      } else {
        LazyColumn(
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          items(filtered, key = { it.id }) { link ->
            SavedLinkCard(link = link, onRestore = { onRestore(link) }, onDelete = { onDelete(link.id) })
          }
        }
      }
    }
  }
}

@Composable
private fun SavedLinkCard(
  link: SavedLink,
  onRestore: () -> Unit,
  onDelete: () -> Unit,
) {
  val category = LinkCategory.fromRaw(link.linkType)
  val timestampText = remember(link.updatedAt, link.createdAt) {
    formatTimestamp(link.updatedAt ?: link.createdAt)
  }

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(CarbonCard)
        .border(1.dp, CarbonStroke, RoundedCornerShape(16.dp))
        .clickable(onClick = onRestore)
        .padding(12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (link.videoId.isNotBlank()) {
      AsyncImage(
        model = "https://i.ytimg.com/vi/${link.videoId}/hqdefault.jpg",
        contentDescription = link.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(width = 84.dp, height = 56.dp).clip(RoundedCornerShape(10.dp)),
      )
    } else {
      Box(
        modifier =
          Modifier.size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CarbonElevated)
            .border(1.dp, ElectricBlue.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Default.Language,
          contentDescription = null,
          tint = CyanGlow,
          modifier = Modifier.size(22.dp),
        )
      }
    }

    Spacer(Modifier.width(12.dp))

    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = category.label.uppercase(),
          style = MaterialTheme.typography.labelSmall,
          color = if (category == LinkCategory.YOUTUBE_SHORTS) PurpleSoft else CyanGlow,
        )
        if (link.panelUrls.size > 1) {
          Text(
            text = "• ${link.panelUrls.size} panels",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
          )
        }
      }
      Text(
        text = link.title,
        style = MaterialTheme.typography.titleSmall,
        color = TextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "${link.url} • $timestampText",
        style = MaterialTheme.typography.bodySmall,
        color = TextMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    IconButton(onClick = onRestore) {
      Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Restore", tint = CyanGlow)
    }
    IconButton(onClick = onDelete) {
      Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextSecondary)
    }
  }
}

@Composable
private fun HistoryEntriesList(
  state: UiState<List<HistoryEntry>>,
  query: String,
  onOpen: (HistoryEntry) -> Unit,
  onDelete: (String) -> Unit,
) {
  when (state) {
    is UiState.Loading -> {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = PurpleSoft)
      }
    }
    is UiState.Error -> {
      Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(text = state.message, style = MaterialTheme.typography.bodyMedium, color = CrimsonAlert)
      }
    }
    is UiState.Success -> {
      val filtered =
        remember(state.data, query) {
          val q = query.trim().lowercase()
          if (q.isEmpty()) state.data
          else state.data.filter { it.title.lowercase().contains(q) || it.url.lowercase().contains(q) }
        }
      if (filtered.isEmpty()) {
        EmptyLibraryState(
          icon = Icons.Default.History,
          title = "View History Empty",
          subtitle = "URLs you validate or preview on the dashboard will appear here automatically.",
        )
      } else {
        LazyColumn(
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          items(filtered, key = { it.id }) { entry ->
            val category = LinkCategory.fromRaw(entry.entryType)
            val ts = remember(entry.createdAt) { formatTimestamp(entry.createdAt) }
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(CarbonCard)
                  .border(1.dp, CarbonStroke, RoundedCornerShape(14.dp))
                  .clickable { onOpen(entry) }
                  .padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector =
                  if (entry.videoId.isNotBlank()) Icons.Default.PlayCircle else Icons.Default.Language,
                contentDescription = null,
                tint = if (category == LinkCategory.YOUTUBE_SHORTS) PurpleSoft else CyanGlow,
                modifier = Modifier.size(24.dp),
              )
              Spacer(Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = entry.title,
                  style = MaterialTheme.typography.titleSmall,
                  color = TextPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${entry.url} • $ts",
                  style = MaterialTheme.typography.bodySmall,
                  color = TextMuted,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              IconButton(onClick = { onDelete(entry.id) }) {
                Icon(Icons.Default.Delete, contentDescription = "Remove history item", tint = TextSecondary)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyLibraryState(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  title: String,
  subtitle: String,
) {
  Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(icon, contentDescription = null, tint = PurpleSoft, modifier = Modifier.size(48.dp))
      Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
      Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
  }
}

private fun formatTimestamp(ts: Timestamp?): String {
  val date = (ts ?: Timestamp.now()).toDate()
  return SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(date)
}
