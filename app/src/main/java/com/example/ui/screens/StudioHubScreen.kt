package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.InnerSpaceUiState
import com.example.ui.InnerSpaceViewModel
import com.example.ui.StudioSubTab
import com.example.ui.components.HubSubTabRow

@Composable
fun StudioHubScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
      HubSubTabRow(
        items = StudioSubTab.entries,
        selected = state.studioTab,
        labelOf = { it.label },
        tagPrefix = "studio_tab",
        onSelect = { viewModel.openStudioTab(it) },
      )
    }
    when (state.studioTab) {
      StudioSubTab.CREATOR -> ContentCreatorScreen(state, viewModel)
      StudioSubTab.STUDY -> StudyManagerScreen(state, viewModel)
    }
  }
}
