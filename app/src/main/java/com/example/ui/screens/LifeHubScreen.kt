package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.InnerSpaceUiState
import com.example.ui.InnerSpaceViewModel
import com.example.ui.LifeSubTab
import com.example.ui.components.HubSubTabRow

@Composable
fun LifeHubScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
      HubSubTabRow(
        items = LifeSubTab.entries,
        selected = state.lifeTab,
        labelOf = { it.label },
        tagPrefix = "life_tab",
        onSelect = { viewModel.openLifeTab(it) },
      )
    }
    when (state.lifeTab) {
      LifeSubTab.DIARY -> DiaryScreen(state, viewModel)
      LifeSubTab.VOICE -> VoiceNotesScreen(state, viewModel)
      LifeSubTab.HABITS -> HabitsWellnessScreen(state, viewModel)
      LifeSubTab.GOALS -> GoalsScreen(state, viewModel)
      LifeSubTab.FINANCE -> FinanceScreen(state, viewModel)
    }
  }
}
