package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.GrowthContentType
import com.example.data.model.GrowthMetric
import com.example.data.model.ShortsTip
import com.example.data.model.UiState
import com.example.ui.components.GenuineViewDisclosureBanner
import com.example.ui.components.GrowthTrendChart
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
import java.text.NumberFormat
import java.util.Locale

@Composable
fun GrowthScreen(
  growthState: UiState<List<GrowthMetric>>,
  shortsTips: List<ShortsTip>,
  completedTipIds: Set<String>,
  onLogMetric:
    (
      label: String,
      videoUrl: String,
      contentType: GrowthContentType,
      genuineViews: Long,
      subscribers: Long,
      likesCount: Long,
      ctrPercent: Double,
      avgViewDurationSec: Long,
      notes: String,
    ) -> Unit,
  onUpdateMetric:
    (
      metricId: String,
      genuineViews: Long,
      subscribers: Long,
      likesCount: Long,
      ctrPercent: Double,
      avgViewDurationSec: Long,
      notes: String,
    ) -> Unit,
  onDeleteMetric: (String) -> Unit,
  onToggleTip: (String) -> Unit,
  onBackToDashboard: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackToDashboard)

  var showAddDialog by remember { mutableStateOf(false) }
  var editingMetric by remember { mutableStateOf<GrowthMetric?>(null) }

  val metrics = (growthState as? UiState.Success)?.data ?: emptyList()
  val latestViews = metrics.firstOrNull()?.genuineViews ?: 0L
  val latestSubs = metrics.firstOrNull()?.subscribers ?: 0L
  val subDelta =
    if (metrics.size >= 2) latestSubs - metrics.last().subscribers else 0L
  val avgCtr =
    if (metrics.isNotEmpty()) metrics.map { it.ctrPercent }.average() else 0.0
  val avgDuration =
    if (metrics.isNotEmpty()) metrics.map { it.avgViewDurationSec }.average().toLong() else 0L

  LazyColumn(
    contentPadding = PaddingValues(14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = modifier.fillMaxSize().background(ObsidianBlack).testTag("growth_screen_list"),
  ) {
    // Header + Log Snapshot CTA
    item {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
              Brush.linearGradient(
                listOf(ElectricBlue.copy(alpha = 0.2f), NeonPurple.copy(alpha = 0.22f))
              )
            )
            .border(1.dp, ElectricBlue.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "YouTube Growth Studio",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
          )
          Text(
            text = "Track genuine views, subscribers & Shorts performance",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }
        Spacer(Modifier.width(10.dp))
        Button(
          onClick = { showAddDialog = true },
          colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(48.dp).testTag("log_growth_metric_button"),
        ) {
          Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text("Log")
        }
      }
    }

    // KPI Cards Row
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          KpiStatCard(
            icon = Icons.Default.Visibility,
            label = "Genuine Views",
            value = formatCompact(latestViews),
            accent = CyanGlow,
            sublabel = "${metrics.size} tracked entries",
            modifier = Modifier.weight(1f),
          )
          KpiStatCard(
            icon = Icons.Default.People,
            label = "Subscribers",
            value = formatCompact(latestSubs),
            accent = PurpleSoft,
            sublabel =
              when {
                subDelta > 0 -> "+${formatCompact(subDelta)} growth"
                subDelta < 0 -> "${formatCompact(subDelta)} change"
                else -> "Channel total"
              },
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          KpiStatCard(
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            label = "Avg CTR",
            value = String.format(Locale.US, "%.1f%%", avgCtr),
            accent = EmeraldPulse,
            sublabel = "Thumbnail & title pull",
            modifier = Modifier.weight(1f),
          )
          KpiStatCard(
            icon = Icons.Default.TipsAndUpdates,
            label = "Avg Watch Time",
            value = "${avgDuration}s",
            accent = ElectricBlue,
            sublabel = "Retention signal",
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    // Custom Canvas Growth Trajectory Chart
    item { GrowthTrendChart(metrics = metrics) }

    // Video Performance Dashboard Section
    item {
      Text(
        text = "Video Performance Dashboard",
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
        modifier = Modifier.padding(top = 4.dp),
      )
    }

    when (growthState) {
      is UiState.Loading -> {
        item {
          Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = CyanGlow)
          }
        }
      }
      is UiState.Error -> {
        item {
          Text(
            text = growthState.message,
            style = MaterialTheme.typography.bodySmall,
            color = CrimsonAlert,
          )
        }
      }
      is UiState.Success -> {
        if (metrics.isEmpty()) {
          item {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(16.dp))
                  .background(CarbonCard)
                  .border(1.dp, CarbonStroke, RoundedCornerShape(16.dp))
                  .padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "No Genuine Snapshots Logged Yet",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
              )
              Text(
                text =
                  "Tap '+ Log' above to record real YouTube Studio views, subscribers, CTR, and retention for your Shorts or videos.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
            }
          }
        } else {
          items(metrics, key = { it.id }) { metric ->
            PerformanceMetricCard(
              metric = metric,
              onEdit = { editingMetric = metric },
              onDelete = { onDeleteMetric(metric.id) },
            )
          }
        }
      }
    }

    // Tips for Improving Shorts Engagement
    item {
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Shorts Engagement Playbook",
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
        )
        Text(
          text = "${completedTipIds.size}/${shortsTips.size} applied",
          style = MaterialTheme.typography.labelSmall,
          color = EmeraldPulse,
        )
      }
    }

    items(shortsTips, key = { it.id }) { tip ->
      ShortsTipCard(
        tip = tip,
        isCompleted = tip.id in completedTipIds,
        onToggleComplete = { onToggleTip(tip.id) },
      )
    }

    item {
      GenuineViewDisclosureBanner(modifier = Modifier.padding(bottom = 16.dp))
    }
  }

  if (showAddDialog) {
    GrowthMetricDialog(
      initialMetric = null,
      onDismiss = { showAddDialog = false },
      onConfirm = { label, url, type, views, subs, likes, ctr, duration, notes ->
        showAddDialog = false
        onLogMetric(label, url, type, views, subs, likes, ctr, duration, notes)
      },
    )
  }

  val targetEdit = editingMetric
  if (targetEdit != null) {
    GrowthMetricDialog(
      initialMetric = targetEdit,
      onDismiss = { editingMetric = null },
      onConfirm = { _, _, _, views, subs, likes, ctr, duration, notes ->
        editingMetric = null
        onUpdateMetric(targetEdit.id, views, subs, likes, ctr, duration, notes)
      },
    )
  }
}

@Composable
private fun KpiStatCard(
  icon: ImageVector,
  label: String,
  value: String,
  accent: Color,
  sublabel: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(CarbonCard)
        .border(1.dp, CarbonStroke, RoundedCornerShape(16.dp))
        .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
      Spacer(Modifier.width(6.dp))
      Text(text = label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    }
    Text(
      text = value,
      style = MaterialTheme.typography.headlineSmall,
      fontWeight = FontWeight.Bold,
      color = TextPrimary,
    )
    Text(
      text = sublabel,
      style = MaterialTheme.typography.bodySmall,
      color = TextMuted,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun PerformanceMetricCard(
  metric: GrowthMetric,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val contentType = GrowthContentType.fromRaw(metric.contentType)
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(CarbonCard)
        .border(1.dp, CarbonStroke, RoundedCornerShape(16.dp))
        .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      if (metric.videoId.isNotBlank()) {
        AsyncImage(
          model = "https://i.ytimg.com/vi/${metric.videoId}/hqdefault.jpg",
          contentDescription = metric.label,
          contentScale = ContentScale.Crop,
          modifier = Modifier.size(width = 76.dp, height = 48.dp).clip(RoundedCornerShape(8.dp)),
        )
        Spacer(Modifier.width(10.dp))
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = contentType.label.uppercase(),
          style = MaterialTheme.typography.labelSmall,
          color = if (contentType == GrowthContentType.SHORTS) PurpleSoft else CyanGlow,
        )
        Text(
          text = metric.label,
          style = MaterialTheme.typography.titleSmall,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      IconButton(onClick = onEdit) {
        Icon(Icons.Default.Edit, contentDescription = "Update snapshot", tint = CyanGlow)
      }
      IconButton(onClick = onDelete) {
        Icon(Icons.Default.Delete, contentDescription = "Delete snapshot", tint = TextSecondary)
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      MetricPill("Views", formatCompact(metric.genuineViews))
      MetricPill("Subs", formatCompact(metric.subscribers))
      MetricPill("CTR", String.format(Locale.US, "%.1f%%", metric.ctrPercent))
      MetricPill("Avg", "${metric.avgViewDurationSec}s")
    }

    if (metric.notes.isNotBlank()) {
      Text(
        text = metric.notes,
        style = MaterialTheme.typography.bodySmall,
        color = TextSecondary,
      )
    }
  }
}

@Composable
private fun MetricPill(label: String, value: String) {
  Column(
    modifier =
      Modifier.clip(RoundedCornerShape(10.dp))
        .background(CarbonElevated)
        .padding(horizontal = 10.dp, vertical = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    Text(text = value, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
  }
}

@Composable
private fun ShortsTipCard(
  tip: ShortsTip,
  isCompleted: Boolean,
  onToggleComplete: () -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(CarbonCard)
        .border(
          1.dp,
          if (isCompleted) EmeraldPulse.copy(alpha = 0.5f) else CarbonStroke,
          RoundedCornerShape(16.dp),
        )
        .clickable { expanded = !expanded }
        .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onToggleComplete, modifier = Modifier.size(36.dp)) {
        Icon(
          imageVector =
            if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
          contentDescription = "Mark tip applied",
          tint = if (isCompleted) EmeraldPulse else TextMuted,
        )
      }
      Spacer(Modifier.width(6.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${tip.category} • ${tip.impactLabel}",
          style = MaterialTheme.typography.labelSmall,
          color = PurpleSoft,
        )
        Text(
          text = tip.title,
          style = MaterialTheme.typography.titleSmall,
          color = TextPrimary,
        )
      }
      Icon(
        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
        contentDescription = if (expanded) "Collapse" else "Expand",
        tint = TextSecondary,
      )
    }

    AnimatedVisibility(visible = expanded) {
      Column(
        modifier = Modifier.padding(start = 42.dp, top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(text = tip.summary, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(
          text = "Action: ${tip.actionStep}",
          style = MaterialTheme.typography.bodySmall,
          color = CyanGlow,
        )
      }
    }
  }
}

@Composable
private fun GrowthMetricDialog(
  initialMetric: GrowthMetric?,
  onDismiss: () -> Unit,
  onConfirm:
    (
      label: String,
      videoUrl: String,
      contentType: GrowthContentType,
      genuineViews: Long,
      subscribers: Long,
      likesCount: Long,
      ctrPercent: Double,
      avgViewDurationSec: Long,
      notes: String,
    ) -> Unit,
) {
  val isEdit = initialMetric != null
  var label by remember { mutableStateOf(initialMetric?.label ?: "") }
  var videoUrl by remember { mutableStateOf(initialMetric?.videoUrl ?: "") }
  var contentType by remember {
    mutableStateOf(
      if (initialMetric != null) GrowthContentType.fromRaw(initialMetric.contentType)
      else GrowthContentType.SHORTS
    )
  }
  var viewsText by remember { mutableStateOf(initialMetric?.genuineViews?.toString() ?: "") }
  var subsText by remember { mutableStateOf(initialMetric?.subscribers?.toString() ?: "") }
  var likesText by remember { mutableStateOf(initialMetric?.likesCount?.toString() ?: "0") }
  var ctrText by remember { mutableStateOf(initialMetric?.ctrPercent?.toString() ?: "5.0") }
  var durationText by remember {
    mutableStateOf(initialMetric?.avgViewDurationSec?.toString() ?: "25")
  }
  var notes by remember { mutableStateOf(initialMetric?.notes ?: "") }
  var validationError by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = CarbonCard,
    title = {
      Text(
        text = if (isEdit) "Update Genuine Metrics" else "Log Genuine YouTube Snapshot",
        color = TextPrimary,
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (!isEdit) {
          OutlinedTextField(
            value = label,
            onValueChange = { label = it },
            label = { Text("Video or Channel Name") },
            singleLine = true,
          )
          OutlinedTextField(
            value = videoUrl,
            onValueChange = { videoUrl = it },
            label = { Text("YouTube URL (optional)") },
            singleLine = true,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            GrowthContentType.entries.forEach { type ->
              FilterChip(
                selected = contentType == type,
                onClick = { contentType = type },
                label = { Text(type.label) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ElectricBlue,
                    selectedLabelColor = TextPrimary,
                  ),
              )
            }
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = viewsText,
            onValueChange = { viewsText = it },
            label = { Text("Genuine Views") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = subsText,
            onValueChange = { subsText = it },
            label = { Text("Subscribers") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = ctrText,
            onValueChange = { ctrText = it },
            label = { Text("CTR %") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = durationText,
            onValueChange = { durationText = it },
            label = { Text("Avg Sec") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = likesText,
            onValueChange = { likesText = it },
            label = { Text("Likes") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }

        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it.take(500) },
          label = { Text("Creator Notes (Hook / Retention)") },
          maxLines = 3,
        )

        if (validationError != null) {
          Text(
            text = validationError ?: "",
            style = MaterialTheme.typography.bodySmall,
            color = CrimsonAlert,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val views = viewsText.trim().toLongOrNull()
          val subs = subsText.trim().toLongOrNull()
          val likes = likesText.trim().toLongOrNull() ?: 0L
          val ctr = ctrText.trim().toDoubleOrNull() ?: 0.0
          val duration = durationText.trim().toLongOrNull() ?: 0L
          if (views == null || views < 0 || subs == null || subs < 0) {
            validationError = "Enter valid non-negative Genuine Views and Subscribers."
            return@Button
          }
          if (ctr < 0.0 || ctr > 100.0) {
            validationError = "CTR % must be between 0 and 100."
            return@Button
          }
          onConfirm(
            label.trim(),
            videoUrl.trim(),
            contentType,
            views,
            subs,
            likes.coerceAtLeast(0L),
            ctr,
            duration.coerceAtLeast(0L),
            notes.trim(),
          )
        },
        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
      ) {
        Text(if (isEdit) "Update" else "Save")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = TextSecondary)
      }
    },
  )
}

private fun formatCompact(value: Long): String {
  return when {
    value >= 1_000_000L -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
    value >= 10_000L -> String.format(Locale.US, "%.1fK", value / 1_000.0)
    else -> NumberFormat.getIntegerInstance(Locale.US).format(value)
  }
}
