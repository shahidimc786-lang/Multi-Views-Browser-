package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AbidBrandTopBar(
  userEmail: String?,
  isPreviewRunning: Boolean,
  activePanelCount: Int,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var menuExpanded by remember { mutableStateOf(false) }
  var showAboutDialog by remember { mutableStateOf(false) }

  Surface(
    modifier = modifier.fillMaxWidth(),
    color = ObsidianBlack,
    tonalElevation = 0.dp,
  ) {
    Column {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier =
              Modifier.size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                  Brush.linearGradient(
                    colors = listOf(ElectricBlue, NeonPurple)
                  )
                ),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Default.GridView,
              contentDescription = "Abid Multi View logo",
              tint = TextPrimary,
              modifier = Modifier.size(22.dp),
            )
          }

          Spacer(Modifier.width(12.dp))

          Column {
            Text(
              text = "ABID MULTI VIEW",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "by MD ABID RAHMAN",
                style = MaterialTheme.typography.labelMedium,
                color = PurpleSoft,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (isPreviewRunning) {
                Spacer(Modifier.width(8.dp))
                Box(
                  modifier =
                    Modifier.clip(RoundedCornerShape(50))
                      .background(EmeraldPulse.copy(alpha = 0.16f))
                      .border(1.dp, EmeraldPulse.copy(alpha = 0.5f), RoundedCornerShape(50))
                      .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                  Text(
                    text = "LIVE • $activePanelCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldPulse,
                  )
                }
              }
            }
          }
        }

        Box {
          IconButton(
            onClick = { menuExpanded = true },
            modifier = Modifier.testTag("account_menu_button"),
          ) {
            Box(
              modifier =
                Modifier.size(36.dp)
                  .clip(CircleShape)
                  .background(CarbonElevated)
                  .border(1.dp, ElectricBlue.copy(alpha = 0.6f), CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = (userEmail?.firstOrNull()?.uppercaseChar() ?: 'A').toString(),
                style = MaterialTheme.typography.labelLarge,
                color = CyanGlow,
              )
            }
          }

          DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = CarbonCard,
          ) {
            if (!userEmail.isNullOrBlank()) {
              DropdownMenuItem(
                text = {
                  Text(
                    text = userEmail,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                  )
                },
                onClick = {},
                enabled = false,
              )
            }
            DropdownMenuItem(
              text = { Text("About & Transparency", color = TextPrimary) },
              leadingIcon = {
                Icon(Icons.Default.Info, contentDescription = null, tint = CyanGlow)
              },
              onClick = {
                menuExpanded = false
                showAboutDialog = true
              },
            )
            DropdownMenuItem(
              text = { Text("Sign Out", color = MaterialTheme.colorScheme.error) },
              leadingIcon = {
                Icon(
                  Icons.AutoMirrored.Filled.Logout,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.error,
                )
              },
              onClick = {
                menuExpanded = false
                onSignOut()
              },
              modifier = Modifier.testTag("sign_out_menu_item"),
            )
          }
        }
      }

      Box(
        modifier =
          Modifier.fillMaxWidth()
            .size(height = 1.dp, width = 1.dp)
            .background(
              Brush.horizontalGradient(
                colors =
                  listOf(
                    CarbonStroke.copy(alpha = 0.2f),
                    ElectricBlue.copy(alpha = 0.45f),
                    NeonPurple.copy(alpha = 0.45f),
                    CarbonStroke.copy(alpha = 0.2f),
                  )
              )
            )
      )
    }
  }

  if (showAboutDialog) {
    AlertDialog(
      onDismissRequest = { showAboutDialog = false },
      containerColor = CarbonCard,
      title = {
        Text(
          text = "ABID MULTI VIEW",
          style = MaterialTheme.typography.headlineSmall,
          color = TextPrimary,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Developer: MD ABID RAHMAN",
            style = MaterialTheme.typography.titleSmall,
            color = PurpleSoft,
          )
          Text(
            text =
              "Multi-view browser dashboard supporting 1 to 100 responsive panels, safe YouTube & Shorts layout previewing, and genuine creator growth tracking.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
          Text(
            text =
              "Transparency Notice: Preview playback is strictly for content verification and responsiveness testing. Preview plays do not generate or count as genuine YouTube views.",
            style = MaterialTheme.typography.bodySmall,
            color = CyanGlow,
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { showAboutDialog = false }) {
          Text("Close", color = ElectricBlue)
        }
      },
    )
  }
}

@Composable
fun GenuineViewDisclosureBanner(modifier: Modifier = Modifier) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(CarbonElevated.copy(alpha = 0.85f))
        .border(1.dp, ElectricBlue.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
        .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = Icons.Default.VerifiedUser,
      contentDescription = "Transparency notice",
      tint = CyanGlow,
      modifier = Modifier.size(18.dp),
    )
    Spacer(Modifier.width(10.dp))
    Text(
      text = "Preview plays are for testing & layout review only — they do not count as YouTube views.",
      style = MaterialTheme.typography.bodySmall,
      color = TextSecondary,
    )
  }
}
