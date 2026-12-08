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
import com.example.data.local.TimetableSlot
import com.example.ui.InnerSpaceUiState
import com.example.ui.InnerSpaceViewModel
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.SpaceCard
import com.example.ui.components.dayOfWeekShort
import java.util.Calendar

@Composable
fun TimetableScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
) {
  val todayDow = ((Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
  var selectedDay by remember { mutableIntStateOf(todayDow) }
  var showDialog by remember { mutableStateOf(false) }
  var editingSlot by remember { mutableStateOf<TimetableSlot?>(null) }

  val daySlots = state.data.timetable.filter { it.dayOfWeek == selectedDay }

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
            Text("Weekly Timetable", style = MaterialTheme.typography.titleLarge)
            Text(
              "Monday to Sunday • Study, Work, Creator, Exercise & Rest",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Button(
            onClick = {
              editingSlot = null
              showDialog = true
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("timetable_add_slot"),
          ) {
            Icon(Icons.Filled.Add, contentDescription = "Add slot")
            Spacer(Modifier.width(6.dp))
            Text("Slot")
          }
        }
        Spacer(Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          (1..7).forEach { day ->
            FilterChip(
              selected = selectedDay == day,
              onClick = { selectedDay = day },
              label = { Text(dayOfWeekShort(day)) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("timetable_day_$day"),
            )
          }
        }
      }
    }

    if (daySlots.isEmpty()) {
      item {
        EmptyStateBanner(
          icon = Icons.Filled.CalendarViewWeek,
          title = "No blocks on ${dayOfWeekShort(selectedDay)}",
          hint = "Add study, work, content creation, exercise, or rest time slots.",
          actionLabel = "Add Time Slot",
          onAction = {
            editingSlot = null
            showDialog = true
          },
        )
      }
    } else {
      items(daySlots, key = { it.id }) { slot ->
        SpaceCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${slot.startTime} – ${slot.endTime}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Spacer(Modifier.height(2.dp))
              Text(slot.title, style = MaterialTheme.typography.titleMedium)
              Spacer(Modifier.height(4.dp))
              AssistChip(onClick = {}, label = { Text(slot.category) })
              if (slot.notes.isNotBlank()) {
                Text(slot.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
            Row {
              IconButton(
                onClick = {
                  editingSlot = slot
                  showDialog = true
                },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Filled.Edit, contentDescription = "Edit slot")
              }
              IconButton(
                onClick = { viewModel.deleteTimetableSlot(slot) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete slot")
              }
            }
          }
        }
      }
    }
  }

  if (showDialog) {
    TimetableSlotDialog(
      initial = editingSlot,
      defaultDay = selectedDay,
      onDismiss = { showDialog = false },
      onSave = { slot ->
        viewModel.saveTimetableSlot(slot)
        showDialog = false
      },
    )
  }
}

@Composable
private fun TimetableSlotDialog(
  initial: TimetableSlot?,
  defaultDay: Int,
  onDismiss: () -> Unit,
  onSave: (TimetableSlot) -> Unit,
) {
  var title by remember { mutableStateOf(initial?.title ?: "") }
  var startTime by remember { mutableStateOf(initial?.startTime ?: "09:00") }
  var endTime by remember { mutableStateOf(initial?.endTime ?: "10:30") }
  var category by remember { mutableStateOf(initial?.category ?: "STUDY") }
  var notes by remember { mutableStateOf(initial?.notes ?: "") }
  var dayOfWeek by remember { mutableIntStateOf(initial?.dayOfWeek ?: defaultDay) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "Add Timetable Block" else "Edit Timetable Block") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Activity title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("timetable_title_input"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = startTime,
            onValueChange = { startTime = it },
            label = { Text("Start (HH:MM)") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = endTime,
            onValueChange = { endTime = it },
            label = { Text("End (HH:MM)") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          (1..7).forEach { d ->
            FilterChip(selected = dayOfWeek == d, onClick = { dayOfWeek = d }, label = { Text(dayOfWeekShort(d)) })
          }
        }
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("STUDY", "WORK", "CONTENT", "EXERCISE", "REST", "CUSTOM").forEach { c ->
            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
          }
        }
        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it },
          label = { Text("Notes") },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.isNotBlank()) {
            onSave(
              (initial ?: TimetableSlot(dayOfWeek = dayOfWeek, startTime = startTime, endTime = endTime, title = title)).copy(
                dayOfWeek = dayOfWeek,
                startTime = startTime.trim(),
                endTime = endTime.trim(),
                title = title.trim(),
                category = category,
                notes = notes.trim(),
              )
            )
          }
        },
        modifier = Modifier.testTag("timetable_save_button"),
      ) { Text("Save") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    shape = RoundedCornerShape(22.dp),
  )
}
