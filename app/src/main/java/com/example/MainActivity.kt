package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.AbidMultiViewRepository
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.signOutUser
import com.example.data.remote.YouTubeOEmbedService
import com.example.ui.components.AbidBrandTopBar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GrowthScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.VideoPreviewScreen
import com.example.ui.theme.AbidMultiViewTheme
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AbidMultiViewViewModel
import com.example.ui.viewmodel.AppDestination
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      AbidMultiViewTheme {
        AbidAppRoot()
      }
    }
  }
}

@Composable
fun AbidAppRoot(auth: FirebaseAuth = Firebase.auth) {
  val currentUser by
    auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

  val user = currentUser
  if (user == null) {
    AuthScreen(onAuthSuccess = {})
  } else {
    key(user.uid) {
      AuthenticatedAppShell(
        currentUserId = user.uid,
        userEmail = user.email,
      )
    }
  }
}

@Composable
fun AuthenticatedAppShell(
  currentUserId: String,
  userEmail: String?,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }
  val snackbarHostState = remember { SnackbarHostState() }
  var librarySubTab by remember { mutableIntStateOf(0) }

  val viewModel: AbidMultiViewViewModel =
    viewModel(
      key = currentUserId,
      factory =
        viewModelFactory {
          initializer {
            val app =
              checkNotNull(this[APPLICATION_KEY]) {
                "APPLICATION_KEY missing from CreationExtras"
              }
            val databaseId = app.getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(databaseId)
            AbidMultiViewViewModel(
              repository = AbidMultiViewRepository(db),
              oEmbedService = YouTubeOEmbedService.create(),
              currentUserId = currentUserId,
            )
          }
        },
    )

  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val savedLinksState by viewModel.savedLinksState.collectAsStateWithLifecycle()
  val historyState by viewModel.historyState.collectAsStateWithLifecycle()
  val growthMetricsState by viewModel.growthMetricsState.collectAsStateWithLifecycle()

  LaunchedEffect(viewModel) {
    viewModel.snackbarEvents.collect { msg ->
      snackbarHostState.showSnackbar(msg)
    }
  }

  val navItems = remember {
    listOf(
      NavTabItem(
        destination = AppDestination.DASHBOARD,
        selectedIcon = Icons.Filled.GridView,
        unselectedIcon = Icons.Outlined.GridView,
        tag = "nav_dashboard",
      ),
      NavTabItem(
        destination = AppDestination.PREVIEW,
        selectedIcon = Icons.Filled.PlayCircle,
        unselectedIcon = Icons.Outlined.PlayCircle,
        tag = "nav_preview",
      ),
      NavTabItem(
        destination = AppDestination.LIBRARY,
        selectedIcon = Icons.Filled.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks,
        tag = "nav_library",
      ),
      NavTabItem(
        destination = AppDestination.GROWTH,
        selectedIcon = Icons.Filled.Analytics,
        unselectedIcon = Icons.Outlined.Analytics,
        tag = "nav_growth",
      ),
    )
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = ObsidianBlack,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        AbidBrandTopBar(
          userEmail = userEmail,
          isPreviewRunning = uiState.isPreviewRunning,
          activePanelCount = uiState.activeLivePanelIds.size,
          onSignOut = {
            viewModel.stopPreview()
            signOutUser(credentialManager = credentialManager, scope = scope)
          },
        )
      },
      bottomBar = {
        if (!useRail) {
          NavigationBar(
            containerColor = CarbonCard,
            windowInsets = WindowInsets.navigationBars,
          ) {
            navItems.forEach { item ->
              val selected = uiState.currentDestination == item.destination
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.navigateTo(item.destination) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.destination.label,
                  )
                },
                label = {
                  Text(
                    text = item.destination.label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                  )
                },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = CyanGlow,
                    selectedTextColor = TextPrimary,
                    indicatorColor = ElectricBlue.copy(alpha = 0.25f),
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                  ),
                modifier = Modifier.testTag(item.tag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(
            containerColor = CarbonCard,
            modifier = Modifier.fillMaxHeight(),
          ) {
            navItems.forEach { item ->
              val selected = uiState.currentDestination == item.destination
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.navigateTo(item.destination) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.destination.label,
                  )
                },
                label = {
                  Text(
                    text = item.destination.label,
                    style = MaterialTheme.typography.labelSmall,
                  )
                },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = CyanGlow,
                    selectedTextColor = TextPrimary,
                    indicatorColor = ElectricBlue.copy(alpha = 0.25f),
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                  ),
                modifier = Modifier.testTag(item.tag),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          AnimatedContent(
            targetState = uiState.currentDestination,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "screen_transition",
          ) { destination ->
            when (destination) {
              AppDestination.DASHBOARD -> {
                DashboardScreen(
                  state = uiState,
                  onYouTubeInputChange = viewModel::onYouTubeInputChanged,
                  onValidateYouTube = viewModel::validateAndLoadYouTubeUrl,
                  onOpenYouTubePlayer = viewModel::openValidatedYouTubeInPlayer,
                  onSaveYouTubeLink = viewModel::saveValidatedYouTubeLink,
                  onLoadUrlToPanel = viewModel::loadUrlIntoPanel,
                  onPresetSelected = viewModel::applyGridPreset,
                  onAddPanel = viewModel::addPanel,
                  onRemovePanel = viewModel::removePanel,
                  onStartPreview = viewModel::startPreview,
                  onStopPreview = viewModel::stopPreview,
                  onClearAll = viewModel::clearAllPanels,
                  onSaveWorkspace = viewModel::saveWorkspaceLinks,
                  onViewHistory = {
                    librarySubTab = 1
                    viewModel.navigateTo(AppDestination.LIBRARY)
                  },
                  onActivatePanelLive = viewModel::activatePanelLive,
                  onReloadPanel = viewModel::reloadPanel,
                  onFullscreenPanel = viewModel::setFullscreenPanel,
                  onPanelProgress = viewModel::updatePanelProgress,
                  onPanelError = viewModel::setPanelError,
                )
              }
              AppDestination.PREVIEW -> {
                VideoPreviewScreen(
                  state = uiState,
                  onYouTubeInputChange = viewModel::onYouTubeInputChanged,
                  onValidateYouTube = viewModel::validateAndLoadYouTubeUrl,
                  onSaveYouTubeLink = viewModel::saveValidatedYouTubeLink,
                  onLoadIntoMultiView = viewModel::loadUrlIntoFirstAvailablePanel,
                  onBackToDashboard = { viewModel.navigateTo(AppDestination.DASHBOARD) },
                )
              }
              AppDestination.LIBRARY -> {
                LibraryScreen(
                  savedLinksState = savedLinksState,
                  historyState = historyState,
                  initialSubTab = librarySubTab,
                  onRestoreSavedLink = viewModel::restoreSavedLink,
                  onDeleteSavedLink = viewModel::deleteSavedLink,
                  onSaveQuickLink = viewModel::saveQuickLink,
                  onOpenHistoryEntry = viewModel::openHistoryEntry,
                  onDeleteHistoryEntry = viewModel::deleteHistoryEntry,
                  onClearAllHistory = viewModel::clearAllHistory,
                  onBackToDashboard = { viewModel.navigateTo(AppDestination.DASHBOARD) },
                )
              }
              AppDestination.GROWTH -> {
                GrowthScreen(
                  growthState = growthMetricsState,
                  shortsTips = viewModel.shortsTips,
                  completedTipIds = uiState.completedTipIds,
                  onLogMetric = viewModel::logGrowthMetric,
                  onUpdateMetric = viewModel::updateGrowthMetric,
                  onDeleteMetric = viewModel::deleteGrowthMetric,
                  onToggleTip = viewModel::toggleTipCompleted,
                  onBackToDashboard = { viewModel.navigateTo(AppDestination.DASHBOARD) },
                )
              }
            }
          }
        }
      }
    }
  }
}

private data class NavTabItem(
  val destination: AppDestination,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val tag: String,
)
