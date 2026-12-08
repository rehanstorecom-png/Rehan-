package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.GoalItem
import com.example.ui.InnerSpaceUiState
import com.example.ui.InnerSpaceViewModel
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.SpaceCard

@Composable
fun GoalsScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
) {
  var domainFilter by remember { mutableStateOf("ALL") }
  var showDialog by remember { mutableStateOf(false) }
  var editingGoal by remember { mutableStateOf<GoalItem?>(null) }

  val filtered =
    if (domainFilter == "ALL") state.data.goals
    else state.data.goals.filter { it.domain == domainFilter }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      SpaceCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Dreams & Goals", style = MaterialTheme.typography.titleLarge)
            Text(
              "Short-Term, Long-Term • Education, Career, Business, Finance, Growth",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Button(
            onClick = {
              editingGoal = null
              showDialog = true
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("goal_add_button"),
          ) {
            Icon(Icons.Filled.Flag, contentDescription = "Add goal")
            Spacer(Modifier.width(6.dp))
            Text("New")
          }
        }
        Spacer(Modifier.height(10.dp))
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("ALL", "EDUCATION", "CAREER", "BUSINESS", "FINANCIAL", "PERSONAL_DEV").forEach { d ->
            FilterChip(
              selected = domainFilter == d,
              onClick = { domainFilter = d },
              label = { Text(d.replace("_", " ")) },
            )
          }
        }
      }
    }

    if (filtered.isEmpty()) {
      item {
        EmptyStateBanner(
          icon = Icons.Filled.EmojiEvents,
          title = "No dreams or goals yet",
          hint = "Define short-term or long-term goals with clear milestones and track progress.",
          actionLabel = "Add Goal",
          onAction = {
            editingGoal = null
            showDialog = true
          },
        )
      }
    } else {
      items(filtered, key = { it.id }) { goal ->
        SpaceCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(goal.title, style = MaterialTheme.typography.titleMedium)
              Spacer(Modifier.height(4.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AssistChip(onClick = {}, label = { Text(goal.horizon.replace("_", " ")) })
                AssistChip(onClick = {}, label = { Text(goal.domain.replace("_", " ")) })
              }
              if (goal.milestonesText.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text("Milestones: ${goal.milestonesText}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
            Row {
              IconButton(onClick = {
                editingGoal = goal
                showDialog = true
              }) { Icon(Icons.Filled.Edit, contentDescription = "Edit goal") }
              IconButton(onClick = { viewModel.deleteGoal(goal) }) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete goal")
              }
            }
          }
          Spacer(Modifier.height(8.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            LinearProgressIndicator(progress = { goal.progressPercent / 100f }, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(10.dp))
            Text("${goal.progressPercent}%", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.width(8.dp))
            TextButton(onClick = {
              val next = (goal.progressPercent + 10).coerceAtMost(100)
              viewModel.saveGoal(goal.copy(progressPercent = next, isCompleted = next == 100))
            }) {
              Text("+10%")
            }
          }
        }
      }
    }
  }

  if (showDialog) {
    GoalEditorDialog(
      initial = editingGoal,
      onDismiss = { showDialog = false },
      onSave = {
        viewModel.saveGoal(it)
        showDialog = false
      },
    )
  }
}

@Composable
private fun GoalEditorDialog(
  initial: GoalItem?,
  onDismiss: () -> Unit,
  onSave: (GoalItem) -> Unit,
) {
  var title by remember { mutableStateOf(initial?.title ?: "") }
  var horizon by remember { mutableStateOf(initial?.horizon ?: "SHORT_TERM") }
  var domain by remember { mutableStateOf(initial?.domain ?: "PERSONAL_DEV") }
  var targetDate by remember { mutableStateOf(initial?.targetDateIso ?: "") }
  var milestones by remember { mutableStateOf(initial?.milestonesText ?: "") }
  var progress by remember { mutableIntStateOf(initial?.progressPercent ?: 0) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "New Dream or Goal" else "Edit Goal") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Goal title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("goal_title_input"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("SHORT_TERM", "LONG_TERM").forEach { h ->
            FilterChip(selected = horizon == h, onClick = { horizon = h }, label = { Text(h.replace("_", " ")) })
          }
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("EDUCATION", "CAREER", "BUSINESS", "FINANCIAL", "PERSONAL_DEV").forEach { d ->
            FilterChip(selected = domain == d, onClick = { domain = d }, label = { Text(d.replace("_", " ")) })
          }
        }
        OutlinedTextField(
          value = milestones,
          onValueChange = { milestones = it },
          label = { Text("Milestones (comma separated)") },
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = targetDate,
          onValueChange = { targetDate = it },
          label = { Text("Target Date (YYYY-MM-DD)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Text("Progress: $progress%", style = MaterialTheme.typography.labelMedium)
        Slider(value = progress.toFloat(), onValueChange = { progress = it.toInt() }, valueRange = 0f..100f)
      }
    },
    confirmButton = {
      Button(onClick = {
        if (title.isNotBlank()) {
          onSave(
            (initial ?: GoalItem(title = title.trim())).copy(
              title = title.trim(),
              horizon = horizon,
              domain = domain,
              targetDateIso = targetDate.trim(),
              milestonesText = milestones.trim(),
              progressPercent = progress,
              isCompleted = progress >= 100,
            )
          )
        }
      }) { Text("Save") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    shape = RoundedCornerShape(22.dp),
  )
}
