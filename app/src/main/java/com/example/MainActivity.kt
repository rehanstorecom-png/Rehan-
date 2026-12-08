package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.InnerSpaceViewModel
import com.example.ui.MainNavDestination
import com.example.ui.screens.*
import com.example.ui.theme.MyInnerSpaceTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: InnerSpaceViewModel = viewModel()
      val state by viewModel.uiState.collectAsStateWithLifecycle()

      MyInnerSpaceTheme(
        themePreset = state.prefs.themePreset,
        accentChoice = state.prefs.accentChoice,
        fontSizeChoice = state.prefs.fontSize,
      ) {
        MyInnerSpaceRoot(viewModel = viewModel)
      }
    }
  }
}

private data class NavTabSpec(
  val dest: MainNavDestination,
  val label: String,
  val icon: ImageVector,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyInnerSpaceRoot(viewModel: InnerSpaceViewModel) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(state.statusMessage) {
    state.statusMessage?.let { msg ->
      snackbarHostState.showSnackbar(msg)
      viewModel.clearStatusMessage()
    }
  }

  if (state.showSettingsSheet) {
    BackHandler { viewModel.setSettingsOpen(false) }
  } else if (state.selectedNav != MainNavDestination.COMMAND) {
    BackHandler { viewModel.selectNav(MainNavDestination.COMMAND) }
  }

  val navTabs = listOf(
    NavTabSpec(MainNavDestination.COMMAND, "Command", Icons.Filled.Dashboard),
    NavTabSpec(MainNavDestination.PLAN, "Plan", Icons.Filled.CalendarMonth),
    NavTabSpec(MainNavDestination.STUDIO, "Studio", Icons.Filled.AutoStories),
    NavTabSpec(MainNavDestination.LIFE, "Life", Icons.Filled.Favorite),
    NavTabSpec(MainNavDestination.ASSISTANT, "Assistant", Icons.Filled.AutoAwesome),
  )

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isExpanded = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      topBar = {
        TopAppBar(
          title = {
            Column {
              Text(
                text = "MY INNER SPACE",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Free Local-First Sanctuary • ${state.prefs.activeSpaceId}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          },
          actions = {
            IconButton(
              onClick = { viewModel.setSettingsOpen(!state.showSettingsSheet) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("top_settings_button"),
            ) {
              Icon(
                imageVector = if (state.showSettingsSheet) Icons.Filled.Close else Icons.Filled.Tune,
                contentDescription = "Personalize and Security Vault",
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
          ),
        )
      },
      bottomBar = {
        if (!isExpanded && !state.showSettingsSheet) {
          NavigationBar(
            windowInsets = WindowInsets.navigationBars,
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            navTabs.forEach { tab ->
              NavigationBarItem(
                selected = state.selectedNav == tab.dest,
                onClick = { viewModel.selectNav(tab.dest) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) },
                modifier = Modifier.testTag("nav_${tab.dest.route}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      ) {
        if (isExpanded && !state.showSettingsSheet) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            navTabs.forEach { tab ->
              NavigationRailItem(
                selected = state.selectedNav == tab.dest,
                onClick = { viewModel.selectNav(tab.dest) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) },
                modifier = Modifier.testTag("nav_${tab.dest.route}"),
              )
            }
          }
        }

        Box(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          contentAlignment = Alignment.TopCenter,
        ) {
          val contentModifier = Modifier.fillMaxSize().widthIn(max = 880.dp)
          if (state.showSettingsSheet) {
            SettingsVaultScreen(
              state = state,
              viewModel = viewModel,
              onClose = { viewModel.setSettingsOpen(false) },
            )
          } else {
            Crossfade(targetState = state.selectedNav, label = "main_nav") { dest ->
              when (dest) {
                MainNavDestination.COMMAND -> CommandCenterScreen(state, viewModel, contentModifier)
                MainNavDestination.PLAN -> PlanHubScreen(state, viewModel, contentModifier)
                MainNavDestination.STUDIO -> StudioHubScreen(state, viewModel, contentModifier)
                MainNavDestination.LIFE -> LifeHubScreen(state, viewModel, contentModifier)
                MainNavDestination.ASSISTANT -> AssistantScreen(state, viewModel, contentModifier)
              }
            }
          }
        }
      }
    }
  }
}
