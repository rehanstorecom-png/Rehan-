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
import com.example.data.local.HabitItem
import com.example.data.local.ReminderItem
import com.example.ui.InnerSpaceUiState
import com.example.ui.InnerSpaceViewModel
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.SpaceCard

@Composable
fun HabitsWellnessScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
) {
  val today = viewModel.todayIso()
  val waterCount = if (state.prefs.waterDateIso == today) state.prefs.waterTodayCount else 0
  val waterGoal = state.prefs.waterGoalGlasses

  var showAddHabit by remember { mutableStateOf(false) }
  var showSleepDialog by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Water & Hydration + Break Reminder Card
    item {
      SpaceCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Hydration & Wellness", style = MaterialTheme.typography.titleMedium)
            Text(
              "$waterCount / $waterGoal glasses today",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilledTonalIconButton(
              onClick = { viewModel.updateWaterCount(-1) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(Icons.Filled.Remove, contentDescription = "Remove glass")
            }
            Button(
              onClick = { viewModel.updateWaterCount(1) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("water_add_glass"),
            ) {
              Icon(Icons.Filled.LocalDrink, contentDescription = "Add water glass")
              Spacer(Modifier.width(4.dp))
              Text("+1")
            }
          }
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
          progress = { (waterCount.toFloat() / waterGoal.coerceAtLeast(1)).coerceIn(0f, 1f) },
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = {
              viewModel.saveReminder(
                ReminderItem(
                  title = "Drink Water",
                  note = "Hydration check from Habits & Wellness",
                  triggerAtMillis = System.currentTimeMillis() + 60 * 60_000L,
                  repeatType = "DAILY",
                )
              )
              viewModel.showMessage("Water reminder scheduled in 60 minutes.")
            },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Text("Water Reminder")
          }
          OutlinedButton(
            onClick = {
              viewModel.saveReminder(
                ReminderItem(
                  title = "Take a Stretch & Eye Break",
                  note = "Stand up and rest your eyes for 5 minutes",
                  triggerAtMillis = System.currentTimeMillis() + 45 * 60_000L,
                  repeatType = "ONCE",
                )
              )
              viewModel.showMessage("Break reminder scheduled in 45 minutes.")
            },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Text("Break Reminder")
          }
        }
      }
    }

    // Sleep Schedule Card
    item {
      SpaceCard(onClick = { showSleepDialog = true }) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Bedtime, contentDescription = "Sleep schedule", tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(10.dp))
            Column {
              Text("Sleep Schedule", style = MaterialTheme.typography.titleMedium)
              Text(
                "Bedtime: ${state.prefs.sleepBedtime} • Wake: ${state.prefs.sleepWakeTime}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Text("Edit", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
      }
    }

    // Daily Habits Header
    item {
      SpaceCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Daily Habits", style = MaterialTheme.typography.titleLarge)
            Text(
              "Reading, Learning, Walking, Safe Exercise & Custom",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Button(
            onClick = { showAddHabit = true },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("habit_add_button"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = "Add habit")
            Spacer(Modifier.width(6.dp))
            Text("Habit")
          }
        }
      }
    }

    if (state.data.habits.isEmpty()) {
      item {
        EmptyStateBanner(
          icon = Icons.Filled.SelfImprovement,
          title = "No habits tracked yet",
          hint = "Add Reading, Learning, Walking, or Safe Exercise and check in daily.",
          actionLabel = "Add First Habit",
          onAction = { showAddHabit = true },
        )
      }
    } else {
      items(state.data.habits, key = { it.id }) { habit ->
        val checkedToday = habit.lastCheckedDateIso == today
        SpaceCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(habit.title, style = MaterialTheme.typography.titleMedium)
              Text(
                "${habit.category} • Streak: ${habit.streakCount} days • Total: ${habit.totalCheckIns}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              FilledTonalButton(
                onClick = { viewModel.checkInHabitToday(habit) },
                enabled = !checkedToday,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("habit_checkin_${habit.id}"),
              ) {
                Icon(
                  if (checkedToday) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                  contentDescription = "Check in habit",
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(if (checkedToday) "Done" else "Check-in")
              }
              IconButton(onClick = { viewModel.deleteHabit(habit) }) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete habit")
              }
            }
          }
        }
      }
    }
  }

  if (showAddHabit) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("READING") }
    var target by remember { mutableStateOf("20 mins daily") }
    AlertDialog(
      onDismissRequest = { showAddHabit = false },
      title = { Text("New Daily Habit") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Habit name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("habit_title_input"),
          )
          Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("READING", "LEARNING", "WALKING", "EXERCISE", "WATER", "SLEEP", "BREAKS", "CUSTOM").forEach { c ->
              FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
            }
          }
          OutlinedTextField(
            value = target,
            onValueChange = { target = it },
            label = { Text("Target (e.g. 30 min walk)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(onClick = {
          if (title.isNotBlank()) {
            viewModel.saveHabit(HabitItem(title = title.trim(), category = category, targetLabel = target.trim()))
            showAddHabit = false
          }
        }) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { showAddHabit = false }) { Text("Cancel") } },
      shape = RoundedCornerShape(22.dp),
    )
  }

  if (showSleepDialog) {
    var bed by remember { mutableStateOf(state.prefs.sleepBedtime) }
    var wake by remember { mutableStateOf(state.prefs.sleepWakeTime) }
    AlertDialog(
      onDismissRequest = { showSleepDialog = false },
      title = { Text("Sleep Schedule") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = bed, onValueChange = { bed = it }, label = { Text("Bedtime") }, singleLine = true)
          OutlinedTextField(value = wake, onValueChange = { wake = it }, label = { Text("Wake time") }, singleLine = true)
        }
      },
      confirmButton = {
        Button(onClick = {
          viewModel.updateSleepSchedule(bed.trim(), wake.trim())
          showSleepDialog = false
        }) { Text("Save") }
      },
      dismissButton = { TextButton(onClick = { showSleepDialog = false }) { Text("Cancel") } },
      shape = RoundedCornerShape(22.dp),
    )
  }
}
