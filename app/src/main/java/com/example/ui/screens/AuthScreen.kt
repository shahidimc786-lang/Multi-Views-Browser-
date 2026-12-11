package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.onGoogleSignInClicked
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  var isLoading by remember { mutableStateOf(false) }
  var isCheckingAutoSignIn by remember { mutableStateOf(true) }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(Unit) {
    attemptAutoSignIn(
      context = context,
      credentialManager = credentialManager,
      onAuthSuccess = {
        isCheckingAutoSignIn = false
        onAuthSuccess()
      },
      onUnauthenticated = { isCheckingAutoSignIn = false },
      scope = scope,
    )
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(ObsidianBlack, ColorStopDark, ObsidianBlack)
          )
        )
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier.widthIn(max = 520.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      // Hero Banner
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, ElectricBlue.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_hero_banner_1796997785123),
          contentDescription = "Abid Multi View workspace banner",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors =
                    listOf(
                      ObsidianBlack.copy(alpha = 0.15f),
                      ObsidianBlack.copy(alpha = 0.85f),
                    )
                )
              )
              .padding(16.dp),
          contentAlignment = Alignment.BottomStart,
        ) {
          Column {
            Text(
              text = "ABID MULTI VIEW",
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.Bold,
              color = TextPrimary,
            )
            Text(
              text = "Developed by MD ABID RAHMAN",
              style = MaterialTheme.typography.labelLarge,
              color = PurpleSoft,
            )
          }
        }
      }

      // Feature Highlights
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CarbonCard)
            .border(1.dp, CarbonStroke, RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        FeatureBullet(
          icon = Icons.Default.GridView,
          title = "1 to 100 Multi-View Browser Panels",
          subtitle = "Responsive grid optimized for Android phones with live website controls.",
        )
        FeatureBullet(
          icon = Icons.Default.PlayCircleOutline,
          title = "Safe YouTube & Shorts Previewer",
          subtitle = "Validate links, inspect thumbnails, and preview with normal controls.",
        )
        FeatureBullet(
          icon = Icons.Default.Analytics,
          title = "Genuine YouTube Growth Hub",
          subtitle = "Track real views, subscriber growth, and Shorts engagement tips.",
        )
        FeatureBullet(
          icon = Icons.Default.VerifiedUser,
          title = "Cloud Synced Workspaces & History",
          subtitle = "Sign in with Google to save your panel sets and growth snapshots securely.",
        )
      }

      if (errorMessage != null) {
        Text(
          text = errorMessage ?: "",
          style = MaterialTheme.typography.bodySmall,
          color = CrimsonAlert,
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(CrimsonAlert.copy(alpha = 0.12f))
              .border(1.dp, CrimsonAlert.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
              .padding(12.dp),
        )
      }

      Button(
        onClick = {
          errorMessage = null
          isLoading = true
          onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
              isLoading = false
              onAuthSuccess()
            },
            onAuthError = { msg ->
              isLoading = false
              errorMessage = msg
            },
            scope = scope,
            onAuthCancelled = { isLoading = false },
          )
        },
        enabled = !isLoading,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = ElectricBlue,
            contentColor = TextPrimary,
          ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("google_sign_in_button"),
      ) {
        if (isLoading) {
          CircularProgressIndicator(
            modifier = Modifier.size(22.dp),
            color = TextPrimary,
            strokeWidth = 2.5.dp,
          )
          Spacer(Modifier.width(10.dp))
          Text("Signing in...")
        } else {
          Text(
            text = "Sign in with Google",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
        }
      }
    }
  }
}

private val ColorStopDark = androidx.compose.ui.graphics.Color(0xFF0B1022)

@Composable
private fun FeatureBullet(
  icon: ImageVector,
  title: String,
  subtitle: String,
) {
  Row(verticalAlignment = Alignment.Top) {
    Box(
      modifier =
        Modifier.size(36.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(CarbonElevated)
          .border(1.dp, NeonPurple.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = CyanGlow,
        modifier = Modifier.size(19.dp),
      )
    }
    Spacer(Modifier.width(12.dp))
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(text = title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
      Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
  }
}
