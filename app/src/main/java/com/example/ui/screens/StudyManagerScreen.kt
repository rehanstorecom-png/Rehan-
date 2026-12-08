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
import com.example.data.local.StudyItem
import com.example.ui.InnerSpaceUiState
import com.example.ui.InnerSpaceViewModel
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.SpaceCard

@Composable
fun StudyManagerScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
) {
  var showDialog by remember { mutableStateOf(false) }
  var editingItem by remember { mutableStateOf<StudyItem?>(null) }
  var typeFilter by remember { mutableStateOf("ALL") }

  val filtered =
    if (typeFilter == "ALL") state.data.studyItems
    else state.data.studyItems.filter { it.itemType == typeFilter }

  val mins = state.studyTimerSecondsLeft / 60
  val secs = state.studyTimerSecondsLeft % 60
  val timerLabel = "%02d:%02d".format(mins, secs)

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Focus Timer Card
    item {
      SpaceCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Study Focus Timer", style = MaterialTheme.typography.titleMedium)
            Text(
              text = timerLabel,
              style = MaterialTheme.typography.displaySmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = { viewModel.toggleStudyTimer() },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("study_timer_toggle"),
            ) {
              Icon(
                if (state.studyTimerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = "Start or pause study timer",
              )
              Spacer(Modifier.width(4.dp))
              Text(if (state.studyTimerRunning) "Pause" else "Focus")
            }
            OutlinedButton(
              onClick = { viewModel.resetStudyTimer() },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text("Reset")
            }
          }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(15, 25, 45, 60).forEach { m ->
            FilterChip(
              selected = state.studyTimerFocusMinutes == m,
              onClick = { viewModel.setStudyTimerMinutes(m) },
              label = { Text("${m}m") },
            )
          }
        }
      }
    }

    // Study Items Header
    item {
      SpaceCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Subjects & Learning", style = MaterialTheme.typography.titleLarge)
            Text(
              "Chapters, Homework, Assignments, Exam Prep & Revision",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Button(
            onClick = {
              editingItem = null
              showDialog = true
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("study_add_button"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = "Add study item")
            Spacer(Modifier.width(6.dp))
            Text("Add")
          }
        }
        Spacer(Modifier.height(10.dp))
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("ALL", "CHAPTER", "HOMEWORK", "ASSIGNMENT", "EXAM_PREP", "REVISION").forEach { t ->
            FilterChip(
              selected = typeFilter == t,
              onClick = { typeFilter = t },
              label = { Text(t.replace("_", " ")) },
            )
          }
        }
      }
    }

    if (filtered.isEmpty()) {
      item {
        EmptyStateBanner(
          icon = Icons.Filled.School,
          title = "No study items yet",
          hint = "Track subjects, chapters, homework, assignments, and exam revision progress.",
          actionLabel = "Add Study Item",
          onAction = {
            editingItem = null
            showDialog = true
          },
        )
      }
    } else {
      items(filtered, key = { it.id }) { item ->
        SpaceCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("${item.subject} • ${item.chapter}", style = MaterialTheme.typography.titleMedium)
              Spacer(Modifier.height(4.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AssistChip(onClick = {}, label = { Text(item.itemType.replace("_", " ")) })
                if (item.dueDateIso.isNotBlank()) {
                  AssistChip(onClick = {}, label = { Text("Due ${item.dueDateIso}") })
                }
              }
              if (item.notes.isNotBlank()) {
                Text(item.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
            Row {
              IconButton(onClick = {
                editingItem = item
                showDialog = true
              }) { Icon(Icons.Filled.Edit, contentDescription = "Edit study item") }
              IconButton(onClick = { viewModel.deleteStudyItem(item) }) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete study item")
              }
            }
          }
          Spacer(Modifier.height(8.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            LinearProgressIndicator(
              progress = { item.progressPercent / 100f },
              modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(10.dp))
            Text("${item.progressPercent}%", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.width(8.dp))
            TextButton(onClick = {
              val next = (item.progressPercent + 25).coerceAtMost(100)
              viewModel.saveStudyItem(item.copy(progressPercent = next, isCompleted = next == 100))
            }) {
              Text("+25%")
            }
          }
        }
      }
    }
  }

  if (showDialog) {
    StudyEditorDialog(
      initial = editingItem,
      onDismiss = { showDialog = false },
      onSave = {
        viewModel.saveStudyItem(it)
        showDialog = false
      },
    )
  }
}

@Composable
private fun StudyEditorDialog(
  initial: StudyItem?,
  onDismiss: () -> Unit,
  onSave: (StudyItem) -> Unit,
) {
  var subject by remember { mutableStateOf(initial?.subject ?: "") }
  var chapter by remember { mutableStateOf(initial?.chapter ?: "") }
  var itemType by remember { mutableStateOf(initial?.itemType ?: "CHAPTER") }
  var dueDateIso by remember { mutableStateOf(initial?.dueDateIso ?: "") }
  var progress by remember { mutableIntStateOf(initial?.progressPercent ?: 0) }
  var notes by remember { mutableStateOf(initial?.notes ?: "") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "Add Study Item" else "Edit Study Item") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = subject,
          onValueChange = { subject = it },
          label = { Text("Subject") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("study_subject_input"),
        )
        OutlinedTextField(
          value = chapter,
          onValueChange = { chapter = it },
          label = { Text("Chapter / Topic / Task") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("CHAPTER", "HOMEWORK", "ASSIGNMENT", "EXAM_PREP", "REVISION").forEach { t ->
            FilterChip(selected = itemType == t, onClick = { itemType = t }, label = { Text(t.replace("_", " ")) })
          }
        }
        OutlinedTextField(
          value = dueDateIso,
          onValueChange = { dueDateIso = it },
          label = { Text("Due / Exam Date (YYYY-MM-DD)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Text("Progress: $progress%", style = MaterialTheme.typography.labelMedium)
        Slider(
          value = progress.toFloat(),
          onValueChange = { progress = it.toInt() },
          valueRange = 0f..100f,
        )
        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Revision notes") },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(onClick = {
        if (subject.isNotBlank() && chapter.isNotBlank()) {
          onSave(
            (initial ?: StudyItem(subject = subject.trim(), chapter = chapter.trim())).copy(
              subject = subject.trim(),
              chapter = chapter.trim(),
              itemType = itemType,
              dueDateIso = dueDateIso.trim(),
              progressPercent = progress,
              isCompleted = progress >= 100,
              notes = notes.trim(),
            )
          )
        }
      }) { Text("Save") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    shape = RoundedCornerShape(22.dp),
  )
}
