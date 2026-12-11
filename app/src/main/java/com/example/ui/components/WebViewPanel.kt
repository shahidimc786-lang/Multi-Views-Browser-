package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.BrowserPanel
import com.example.data.util.YouTubeUrlParser
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MultiViewPanelCard(
  panel: BrowserPanel,
  isPreviewRunning: Boolean,
  isActiveLive: Boolean,
  compactMode: Boolean,
  onUrlSubmitted: (String) -> Unit,
  onActivateLive: () -> Unit,
  onReload: () -> Unit,
  onFullscreen: () -> Unit,
  onRemove: () -> Unit,
  onProgressChanged: (Int, String?) -> Unit,
  onErrorReceived: (String?) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  var urlDraft by remember(panel.panelId, panel.url) { mutableStateOf(panel.url) }

  val borderColor =
    when {
      panel.errorMessage != null -> AmberWarn.copy(alpha = 0.7f)
      isPreviewRunning && isActiveLive -> ElectricBlue.copy(alpha = 0.8f)
      else -> CarbonStroke
    }

  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(14.dp))
        .background(CarbonCard)
        .border(1.dp, borderColor, RoundedCornerShape(14.dp))
  ) {
    // Panel Header Bar
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .background(CarbonElevated)
          .padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f),
      ) {
        Box(
          modifier =
            Modifier.clip(RoundedCornerShape(6.dp))
              .background(
                if (isPreviewRunning && isActiveLive) EmeraldPulse.copy(alpha = 0.2f)
                else ElectricBlue.copy(alpha = 0.18f)
              )
              .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
          Text(
            text = "#${panel.index}",
            style = MaterialTheme.typography.labelSmall,
            color = if (isPreviewRunning && isActiveLive) EmeraldPulse else CyanGlow,
          )
        }
        Spacer(Modifier.width(6.dp))
        Text(
          text = panel.title,
          style = MaterialTheme.typography.labelMedium,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        if (!compactMode) {
          IconButton(
            onClick = onReload,
            modifier = Modifier.size(32.dp),
          ) {
            Icon(
              Icons.Default.Refresh,
              contentDescription = "Reload panel ${panel.index}",
              tint = TextSecondary,
              modifier = Modifier.size(16.dp),
            )
          }
        }
        IconButton(
          onClick = onFullscreen,
          modifier = Modifier.size(32.dp).testTag("expand_panel_${panel.index}"),
        ) {
          Icon(
            Icons.Default.Fullscreen,
            contentDescription = "Fullscreen panel ${panel.index}",
            tint = CyanGlow,
            modifier = Modifier.size(17.dp),
          )
        }
        IconButton(
          onClick = onRemove,
          modifier = Modifier.size(32.dp).testTag("remove_panel_${panel.index}"),
        ) {
          Icon(
            Icons.Default.Close,
            contentDescription = "Remove panel ${panel.index}",
            tint = TextSecondary,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }

    // Inline URL Input Row
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .background(ObsidianBlack.copy(alpha = 0.65f))
          .padding(horizontal = 8.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Default.Language,
        contentDescription = null,
        tint = TextMuted,
        modifier = Modifier.size(14.dp),
      )
      Spacer(Modifier.width(6.dp))
      BasicTextField(
        value = urlDraft,
        onValueChange = { urlDraft = it },
        singleLine = true,
        textStyle =
          MaterialTheme.typography.bodySmall.copy(
            color = TextPrimary,
            fontFamily = JetBrainsMonoFamily,
          ),
        cursorBrush = SolidColor(CyanGlow),
        keyboardOptions =
          KeyboardOptions(
            keyboardType = KeyboardType.Uri,
            imeAction = ImeAction.Go,
          ),
        keyboardActions =
          KeyboardActions(
            onGo = {
              focusManager.clearFocus()
              onUrlSubmitted(urlDraft)
            }
          ),
        modifier = Modifier.weight(1f).testTag("panel_url_input_${panel.index}"),
        decorationBox = { innerTextField ->
          Box {
            if (urlDraft.isEmpty()) {
              Text(
                text = "Paste URL...",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
              )
            }
            innerTextField()
          }
        },
      )
      if (urlDraft != panel.url && urlDraft.isNotBlank()) {
        Text(
          text = "GO",
          style = MaterialTheme.typography.labelSmall,
          color = CyanGlow,
          modifier =
            Modifier.clip(RoundedCornerShape(6.dp))
              .clickable {
                focusManager.clearFocus()
                onUrlSubmitted(urlDraft)
              }
              .padding(horizontal = 6.dp, vertical = 3.dp),
        )
      }
    }

    if (panel.isLoading && isPreviewRunning && isActiveLive) {
      LinearProgressIndicator(
        progress = { (panel.loadProgress.coerceIn(0, 100)) / 100f },
        modifier = Modifier.fillMaxWidth().height(2.dp),
        color = CyanGlow,
        trackColor = CarbonStroke,
      )
    }

    // Panel Viewport Body
    Box(
      modifier = Modifier.fillMaxWidth().weight(1f).background(ObsidianBlack),
      contentAlignment = Alignment.Center,
    ) {
      when {
        panel.url.isBlank() -> {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(10.dp),
          ) {
            Icon(
              imageVector = Icons.Default.Language,
              contentDescription = null,
              tint = TextMuted,
              modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Ready for URL",
              style = MaterialTheme.typography.labelMedium,
              color = TextMuted,
            )
          }
        }
        panel.errorMessage != null -> {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(10.dp),
          ) {
            Icon(
              imageVector = Icons.Default.WarningAmber,
              contentDescription = "Blocked or failed",
              tint = AmberWarn,
              modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = panel.errorMessage,
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Button(
                onClick = {
                  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(panel.url))
                  runCatching { context.startActivity(intent) }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                modifier = Modifier.height(32.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 2.dp),
              ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(4.dp))
                Text("Open", style = MaterialTheme.typography.labelSmall)
              }
            }
          }
        }
        isPreviewRunning && isActiveLive -> {
          SafePanelWebView(
            url = panel.url,
            reloadNonce = panel.reloadNonce,
            onProgressChanged = onProgressChanged,
            onErrorReceived = onErrorReceived,
            modifier = Modifier.fillMaxSize(),
          )
        }
        else -> {
          // Lightweight standby card (keeps 16/25/100 panels blazing fast on Android phones)
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier =
              Modifier.fillMaxSize()
                .clickable(onClick = onActivateLive)
                .minimumInteractiveComponentSize()
                .padding(8.dp),
          ) {
            Box(
              modifier =
                Modifier.size(36.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(ElectricBlue.copy(alpha = 0.16f))
                  .border(1.dp, NeonPurple.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Load live preview",
                tint = CyanGlow,
                modifier = Modifier.size(20.dp),
              )
            }
            Spacer(Modifier.height(6.dp))
            Text(
              text = YouTubeUrlParser.extractDomainLabel(panel.url),
              style = MaterialTheme.typography.labelMedium,
              color = TextPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = if (isPreviewRunning) "Tap to load live" else "Standby",
              style = MaterialTheme.typography.labelSmall,
              color = TextMuted,
            )
          }
        }
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SafePanelWebView(
  url: String,
  reloadNonce: Int,
  onProgressChanged: (Int, String?) -> Unit,
  onErrorReceived: (String?) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val webView = remember {
    WebView(context).apply {
      layoutParams =
        ViewGroup.LayoutParams(
          ViewGroup.LayoutParams.MATCH_PARENT,
          ViewGroup.LayoutParams.MATCH_PARENT,
        )
      setBackgroundColor(android.graphics.Color.parseColor("#07080D"))
      settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        mediaPlaybackRequiresUserGesture = true
        allowFileAccess = false
        allowContentAccess = false
        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        useWideViewPort = true
        loadWithOverviewMode = true
        setSupportZoom(true)
        builtInZoomControls = true
        displayZoomControls = false
      }
      webChromeClient =
        object : WebChromeClient() {
          override fun onProgressChanged(view: WebView?, newProgress: Int) {
            onProgressChanged(newProgress, view?.title)
          }
        }
      webViewClient =
        object : WebViewClient() {
          override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?,
          ): Boolean {
            val scheme = request?.url?.scheme?.lowercase() ?: return true
            return scheme !in setOf("http", "https")
          }

          override fun onReceivedError(
            view: WebView?,
            request: WebResourceRequest?,
            error: WebResourceError?,
          ) {
            if (request?.isForMainFrame == true) {
              onErrorReceived(
                error?.description?.toString()?.takeIf { it.isNotBlank() }
                  ?: "Site restricted embedding or failed to load"
              )
            }
          }
        }
    }
  }

  LaunchedEffect(url, reloadNonce) {
    if (url.isNotBlank()) {
      onErrorReceived(null)
      webView.onResume()
      webView.loadUrl(url)
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      webView.stopLoading()
      webView.onPause()
      webView.destroy()
    }
  }

  AndroidView(
    factory = { webView },
    modifier = modifier,
  )
}
