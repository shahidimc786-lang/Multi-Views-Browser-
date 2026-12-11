package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.data.model.YouTubePreviewMeta
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SafeYouTubePreviewPlayer(
  meta: YouTubePreviewMeta,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var playerError by remember(meta.videoId) { mutableStateOf<String?>(null) }
  var isPlaying by remember(meta.videoId) { mutableStateOf(false) }
  var reloadCounter by remember(meta.videoId) { mutableIntStateOf(0) }

  val aspect = if (meta.isShorts) 9f / 14f else 16f / 9f

  val bridge = remember {
    object {
      @JavascriptInterface
      fun onPlayerError(code: Int) {
        playerError =
          when (code) {
            101,
            150 ->
              "This video's owner disabled embedded playback (Error $code). Tap 'Open in YouTube' below to watch directly."
            100 -> "This video could not be found or is set to private (Error 100)."
            else -> "YouTube player encountered a playback restriction (Error $code)."
          }
      }

      @JavascriptInterface
      fun onPlayerStateChange(stateCode: Int) {
        isPlaying = stateCode == 1
      }
    }
  }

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
        // Strictly require user gesture — no automated playback or artificial views
        mediaPlaybackRequiresUserGesture = true
        allowFileAccess = false
        allowContentAccess = false
        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
      }
      addJavascriptInterface(bridge, "AbidPlayerBridge")
      webChromeClient = WebChromeClient()
      webViewClient =
        object : WebViewClient() {
          override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?,
          ): Boolean {
            val url = request?.url?.toString() ?: return true
            if (url.startsWith("https://www.youtube.com/watch") || url.startsWith("https://youtu.be")) {
              runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
              return true
            }
            val scheme = request.url?.scheme?.lowercase() ?: return true
            return scheme !in setOf("http", "https")
          }

          override fun onReceivedError(
            view: WebView?,
            request: WebResourceRequest?,
            error: WebResourceError?,
          ) {
            if (request?.isForMainFrame == true) {
              playerError = "Unable to load YouTube embed. Check connection or open externally."
            }
          }
        }
    }
  }

  LaunchedEffect(meta.videoId, reloadCounter) {
    playerError = null
    isPlaying = false
    webView.onResume()
    webView.loadDataWithBaseURL(
      "https://www.youtube-nocookie.com",
      buildYouTubePlayerHtml(meta.videoId),
      "text/html",
      "utf-8",
      null,
    )
  }

  DisposableEffect(Unit) {
    onDispose {
      webView.stopLoading()
      webView.onPause()
      webView.removeJavascriptInterface("AbidPlayerBridge")
      webView.destroy()
    }
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .then(if (meta.isShorts) Modifier.padding(horizontal = 36.dp) else Modifier)
          .aspectRatio(aspect)
          .clip(RoundedCornerShape(18.dp))
          .background(ObsidianBlack)
          .border(1.dp, ElectricBlue.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
      contentAlignment = Alignment.Center,
    ) {
      if (playerError != null) {
        Box(modifier = Modifier.fillMaxSize()) {
          AsyncImage(
            model = meta.thumbnailUrl,
            contentDescription = meta.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier =
              Modifier.fillMaxSize().background(ObsidianBlack.copy(alpha = 0.86f)).padding(16.dp),
            contentAlignment = Alignment.Center,
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Default.WarningAmber,
                contentDescription = "Embedding restricted",
                tint = AmberWarn,
                modifier = Modifier.size(34.dp),
              )
              Text(
                text = "Embedding Restricted",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
              )
              Text(
                text = playerError ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
              Button(
                onClick = {
                  runCatching {
                    context.startActivity(
                      Intent(Intent.ACTION_VIEW, Uri.parse(meta.normalizedWatchUrl))
                    )
                  }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
              ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Open in YouTube")
              }
            }
          }
        }
      } else {
        AndroidView(
          factory = { webView },
          modifier = Modifier.fillMaxSize(),
        )
      }
    }

    // Normal User-Triggered Playback Controls
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(CarbonCard)
          .border(1.dp, CarbonStroke, RoundedCornerShape(14.dp))
          .padding(10.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Button(
        onClick = {
          if (isPlaying) {
            webView.evaluateJavascript("if(window.ytPlayer){window.ytPlayer.pauseVideo();}", null)
          } else {
            webView.evaluateJavascript("if(window.ytPlayer){window.ytPlayer.playVideo();}", null)
          }
        },
        enabled = playerError == null,
        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
        modifier = Modifier.weight(1f).testTag("player_play_pause_button"),
      ) {
        Icon(
          imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(if (isPlaying) "Pause" else "Play")
      }

      OutlinedButton(
        onClick = { reloadCounter++ },
        border = androidx.compose.foundation.BorderStroke(1.dp, CarbonStroke),
        modifier = Modifier.testTag("player_reload_button"),
      ) {
        Icon(Icons.Default.Refresh, contentDescription = "Reload player", tint = CyanGlow, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text("Reload", color = TextPrimary)
      }

      OutlinedButton(
        onClick = {
          runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(meta.normalizedWatchUrl)))
          }
        },
        border = androidx.compose.foundation.BorderStroke(1.dp, NeonPurple.copy(alpha = 0.6f)),
        modifier = Modifier.testTag("player_open_external_button"),
      ) {
        Icon(
          Icons.AutoMirrored.Filled.OpenInNew,
          contentDescription = "Open in YouTube",
          tint = CyanGlow,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

private fun buildYouTubePlayerHtml(videoId: String): String {
  val safeId = videoId.replace(Regex("[^a-zA-Z0-9_-]"), "")
  return """
    <!DOCTYPE html>
    <html>
      <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
        <style>
          html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #07080D; overflow: hidden; }
          #player { width: 100%; height: 100%; }
        </style>
      </head>
      <body>
        <div id="player"></div>
        <script src="https://www.youtube.com/iframe_api"></script>
        <script>
          var ytPlayer;
          function onYouTubeIframeAPIReady() {
            ytPlayer = new YT.Player('player', {
              videoId: '$safeId',
              playerVars: {
                'playsinline': 1,
                'autoplay': 0,
                'loop': 0,
                'controls': 1,
                'rel': 0,
                'modestbranding': 1,
                'origin': 'https://www.youtube-nocookie.com'
              },
              events: {
                'onError': function(e) {
                  if (window.AbidPlayerBridge) { window.AbidPlayerBridge.onPlayerError(e.data); }
                },
                'onStateChange': function(e) {
                  if (window.AbidPlayerBridge) { window.AbidPlayerBridge.onPlayerStateChange(e.data); }
                }
              }
            });
          }
        </script>
      </body>
    </html>
  """.trimIndent()
}
