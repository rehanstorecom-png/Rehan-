package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.PlannerTask
import com.example.ui.InnerSpaceUiState
import com.example.ui.InnerSpaceViewModel
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.ProgressRing
import com.example.ui.components.SpaceCard

@Composable
fun PlannerTasksScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
) {
  var showDialog by remember { mutableStateOf(false) }
  var editingTask by remember { mutableStateOf<PlannerTask?>(null) }
  var filterMode by remember { mutableStateOf("ALL") } // ALL, PENDING, DONE

  val allTasks = state.data.tasks
  val completed = allTasks.count { it.isCompleted }
  val pending = allTasks.size - completed
  val progress = if (allTasks.isEmpty()) 0f else completed.toFloat() / allTasks.size

  val filtered =
    when (filterMode) {
      "PENDING" -> allTasks.filter { !it.isCompleted }
      "DONE" -> allTasks.filter { it.isCompleted }
      else -> allTasks
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      SpaceCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Daily Progress", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
              "$completed completed • $pending pending",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Button(
              onClick = {
                editingTask = null
                showDialog = true
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("planner_add_task_button"),
            ) {
              Icon(Icons.Filled.AddTask, contentDescription = "New task")
              Spacer(Modifier.width(8.dp))
              Text("New Task")
            }
          }
          ProgressRing(
            progress = progress,
            centerText = "${(progress * 100).toInt()}%",
            size = 76.dp,
          )
        }
      }
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("ALL" to "All (${allTasks.size})", "PENDING" to "Pending ($pending)", "DONE" to "Done ($completed)").forEach { (key, label) ->
          FilterChip(
            selected = filterMode == key,
            onClick = { filterMode = key },
            label = { Text(label) },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("planner_filter_${key.lowercase()}"),
          )
        }
      }
    }

    if (filtered.isEmpty()) {
      item {
        EmptyStateBanner(
          icon = Icons.Filled.Checklist,
          title = "No tasks in this view",
          hint = "Add a task with date, deadline, priority, and daily or weekly repeat.",
          actionLabel = "Add Task",
          actionTag = "planner_empty_add",
          onAction = {
            editingTask = null
            showDialog = true
          },
        )
      }
    } else {
      items(filtered, key = { it.id }) { task ->
        SpaceCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
          ) {
            Checkbox(
              checked = task.isCompleted,
              onCheckedChange = { viewModel.toggleTaskComplete(task) },
              modifier = Modifier.testTag("task_checkbox_${task.id}"),
            )
            Column(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
              Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium,
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
              )
              if (task.notes.isNotBlank()) {
                Text(task.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Spacer(Modifier.height(6.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AssistChip(onClick = {}, label = { Text(task.priority) })
                AssistChip(onClick = {}, label = { Text(task.dateIso) })
                if (task.repeatRule != "NONE") {
                  AssistChip(onClick = {}, label = { Text(task.repeatRule) })
                }
              }
              if (task.timeLabel.isNotBlank() || task.deadlineIso.isNotBlank()) {
                Text(
                  text = buildString {
                    if (task.timeLabel.isNotBlank()) append("Time: ${task.timeLabel}")
                    if (task.deadlineIso.isNotBlank()) {
                      if (isNotEmpty()) append(" • ")
                      append("Deadline: ${task.deadlineIso}")
                    }
                  },
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.End,
              ) {
                TextButton(
                  onClick = { viewModel.rescheduleTaskTomorrow(task) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(Icons.Filled.EventRepeat, contentDescription = "Reschedule", modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Tomorrow")
                }
                IconButton(
                  onClick = {
                    editingTask = task
                    showDialog = true
                  },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(Icons.Filled.Edit, contentDescription = "Edit task")
                }
                IconButton(
                  onClick = { viewModel.deleteTask(task) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(Icons.Filled.Delete, contentDescription = "Delete task")
                }
              }
            }
          }
        }
      }
    }
  }

  if (showDialog) {
    TaskEditorDialog(
      initial = editingTask,
      defaultDate = viewModel.todayIso(),
      onDismiss = { showDialog = false },
      onSave = { task ->
        viewModel.saveTask(task)
        showDialog = false
      },
    )
  }
}

@Composable
private fun TaskEditorDialog(
  initial: PlannerTask?,
  defaultDate: String,
  onDismiss: () -> Unit,
  onSave: (PlannerTask) -> Unit,
) {
  var title by remember { mutableStateOf(initial?.title ?: "") }
  var notes by remember { mutableStateOf(initial?.notes ?: "") }
  var dateIso by remember { mutableStateOf(initial?.dateIso?.ifBlank { defaultDate } ?: defaultDate) }
  var timeLabel by remember { mutableStateOf(initial?.timeLabel ?: "") }
  var deadlineIso by remember { mutableStateOf(initial?.deadlineIso ?: "") }
  var priority by remember { mutableStateOf(initial?.priority ?: "MEDIUM") }
  var repeatRule by remember { mutableStateOf(initial?.repeatRule ?: "NONE") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "New Daily Task" else "Edit Task") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Task title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("task_title_input"),
        )
        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Notes (optional)") },
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = dateIso,
            onValueChange = { dateIso = it },
            label = { Text("Date (YYYY-MM-DD)") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = timeLabel,
            onValueChange = { timeLabel = it },
            label = { Text("Time") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        OutlinedTextField(
          value = deadlineIso,
          onValueChange = { deadlineIso = it },
          label = { Text("Deadline (optional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Text("Priority", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("LOW", "MEDIUM", "HIGH", "URGENT").forEach { p ->
            FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) })
          }
        }
        Text("Repeat", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("NONE", "DAILY", "WEEKLY").forEach { r ->
            FilterChip(selected = repeatRule == r, onClick = { repeatRule = r }, label = { Text(r) })
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.isNotBlank()) {
            onSave(
              (initial ?: PlannerTask(title = title.trim(), dateIso = dateIso)).copy(
                title = title.trim(),
                notes = notes.trim(),
                dateIso = dateIso.trim().ifBlank { defaultDate },
                timeLabel = timeLabel.trim(),
                deadlineIso = deadlineIso.trim(),
                priority = priority,
                repeatRule = repeatRule,
              )
            )
          }
        },
        modifier = Modifier.testTag("task_save_button"),
      ) {
        Text("Save")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    shape = RoundedCornerShape(22.dp),
  )
}
