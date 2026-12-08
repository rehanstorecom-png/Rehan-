package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.InnerSpaceUiState
import com.example.ui.InnerSpaceViewModel
import com.example.ui.PlanSubTab
import com.example.ui.components.HubSubTabRow

@Composable
fun PlanHubScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
      HubSubTabRow(
        items = PlanSubTab.entries,
        selected = state.planTab,
        labelOf = { it.label },
        tagPrefix = "plan_tab",
        onSelect = { viewModel.openPlanTab(it) },
      )
    }
    when (state.planTab) {
      PlanSubTab.TASKS -> PlannerTasksScreen(state, viewModel)
      PlanSubTab.TIMETABLE -> TimetableScreen(state, viewModel)
      PlanSubTab.REMINDERS -> RemindersScreen(state, viewModel)
      PlanSubTab.PROJECTS -> ProjectsScreen(state, viewModel)
    }
  }
}
