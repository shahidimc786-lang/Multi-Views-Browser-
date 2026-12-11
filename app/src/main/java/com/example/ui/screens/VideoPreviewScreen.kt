package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.components.GenuineViewDisclosureBanner
import com.example.ui.components.SafeYouTubePreviewPlayer
import com.example.ui.theme.CarbonCard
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
import com.example.ui.viewmodel.DashboardUiState

@Composable
fun VideoPreviewScreen(
  state: DashboardUiState,
  onYouTubeInputChange: (String) -> Unit,
  onValidateYouTube: () -> Unit,
  onSaveYouTubeLink: () -> Unit,
  onLoadIntoMultiView: (String) -> Unit,
  onBackToDashboard: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBackToDashboard)
  val focusManager = LocalFocusManager.current

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .background(ObsidianBlack)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // URL Loader Card
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CarbonCard)
            .border(1.dp, CarbonStroke, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "YouTube Video & Shorts Preview",
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
        )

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
          leadingIcon = { Icon(Icons.Default.Link, contentDescription = null, tint = CyanGlow) },
          trailingIcon = {
            if (state.youtubeInput.isNotEmpty()) {
              IconButton(onClick = { onYouTubeInputChange("") }) {
                Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextSecondary)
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
          modifier = Modifier.fillMaxWidth().testTag("preview_tab_youtube_input"),
        )

        if (state.youtubeError != null) {
          Text(
            text = state.youtubeError,
            style = MaterialTheme.typography.bodySmall,
            color = CrimsonAlert,
          )
        }

        Button(
          onClick = {
            focusManager.clearFocus()
            onValidateYouTube()
          },
          colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("preview_tab_load_button"),
        ) {
          Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Load Video Preview")
        }
      }

      val meta = state.validatedYouTube
      if (meta == null) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .background(CarbonCard)
              .border(1.dp, CarbonStroke, RoundedCornerShape(18.dp))
              .padding(28.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Default.PlayCircleOutline,
            contentDescription = null,
            tint = PurpleSoft,
            modifier = Modifier.size(48.dp),
          )
          Text(
            text = "No Video Loaded Yet",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          Text(
            text =
              "Paste any YouTube or Shorts link above to inspect the thumbnail, title, and normal playback controls.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }
      } else {
        SafeYouTubePreviewPlayer(meta = meta)

        Column(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(CarbonCard)
              .border(1.dp, CarbonStroke, RoundedCornerShape(16.dp))
              .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = if (meta.isShorts) "SHORTS PREVIEW" else "VIDEO PREVIEW",
              style = MaterialTheme.typography.labelSmall,
              color = if (meta.isShorts) PurpleSoft else CyanGlow,
            )
            Text(
              text = "ID: ${meta.videoId}",
              style = MaterialTheme.typography.labelSmall,
              color = TextMuted,
            )
          }

          Text(
            text = meta.title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          Text(
            text = meta.channelName,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = onSaveYouTubeLink,
              border = androidx.compose.foundation.BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.6f)),
              modifier = Modifier.weight(1f).height(46.dp).testTag("preview_save_link_button"),
            ) {
              Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Save Link", color = TextPrimary)
            }

            OutlinedButton(
              onClick = { onLoadIntoMultiView(meta.normalizedWatchUrl) },
              border = androidx.compose.foundation.BorderStroke(1.dp, NeonPurple.copy(alpha = 0.6f)),
              modifier = Modifier.weight(1f).height(46.dp).testTag("preview_send_to_panel_button"),
            ) {
              Icon(Icons.Default.GridView, contentDescription = null, tint = PurpleSoft, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Send to Grid", color = TextPrimary)
            }
          }
        }
      }

      GenuineViewDisclosureBanner()
    }
  }
}
