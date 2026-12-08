package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.ReminderItem
import com.example.ui.InnerSpaceUiState
import com.example.ui.InnerSpaceViewModel
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.SpaceCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RemindersScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
) {
  val context = LocalContext.current
  var hasNotificationPermission by remember {
    mutableStateOf(
      Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    )
  }
  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasNotificationPermission = granted
    }

  var showAddDialog by remember { mutableStateOf(false) }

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
            Text("Alarms & Reminders", style = MaterialTheme.typography.titleLarge)
            Text(
              "One-time, Daily, or Weekly reminders with Snooze & Dismiss",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Button(
            onClick = { showAddDialog = true },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("reminder_add_button"),
          ) {
            Icon(Icons.Filled.AlarmAdd, contentDescription = "Add reminder")
            Spacer(Modifier.width(6.dp))
            Text("Add")
          }
        }
        if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          Spacer(Modifier.height(10.dp))
          FilledTonalButton(
            onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("reminder_grant_notif"),
          ) {
            Icon(Icons.Filled.NotificationsActive, contentDescription = "Grant notification permission")
            Spacer(Modifier.width(8.dp))
            Text("Allow System Notifications")
          }
        }
      }
    }

    // Honest Android Notification & Background Execution Disclosure
    item {
      SpaceCard {
        Row(verticalAlignment = Alignment.Top) {
          Icon(
            Icons.Filled.Info,
            contentDescription = "Background limitations info",
            tint = MaterialTheme.colorScheme.primary,
          )
          Spacer(Modifier.width(10.dp))
          Column {
            Text("Notification & Background Limitations (Honest Guide)", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            Text(
              "Reminders use Android AlarmManager (setAndAllowWhileIdle) and local notifications. On devices with aggressive battery-saver modes, or if notification permission is denied or the device is powered off, background alerts can be delayed by Android Doze mode. Your in-app reminder list always remains available offline.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    if (state.data.reminders.isEmpty()) {
      item {
        EmptyStateBanner(
          icon = Icons.Filled.Alarm,
          title = "No reminders scheduled",
          hint = "Create hydration checks, study alarms, or daily prayer/routine reminders.",
          actionLabel = "Create Reminder",
          onAction = { showAddDialog = true },
        )
      }
    } else {
      items(state.data.reminders, key = { it.id }) { reminder ->
        val formattedTime =
          SimpleDateFormat("EEE, MMM d • hh:mm a", Locale.US).format(Date(reminder.triggerAtMillis))
        SpaceCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(reminder.title, style = MaterialTheme.typography.titleMedium)
              Text(
                text = "$formattedTime • ${reminder.repeatType}${if (reminder.isSnoozed) " (Snoozed)" else ""}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
              )
              if (reminder.note.isNotBlank()) {
                Text(reminder.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
            Switch(
              checked = reminder.isEnabled,
              onCheckedChange = { viewModel.toggleReminderEnabled(reminder) },
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.End,
          ) {
            TextButton(onClick = { viewModel.snoozeReminder(reminder, 10) }) {
              Text("Snooze 10m")
            }
            TextButton(onClick = { viewModel.dismissReminder(reminder) }) {
              Text("Dismiss")
            }
            IconButton(onClick = { viewModel.deleteReminder(reminder) }) {
              Icon(Icons.Filled.Delete, contentDescription = "Delete reminder")
            }
          }
        }
      }
    }
  }

  if (showAddDialog) {
    AddReminderDialog(
      onDismiss = { showAddDialog = false },
      onSave = { title, note, minutesFromNow, repeatType ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
          permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        viewModel.saveReminder(
          ReminderItem(
            title = title,
            note = note,
            triggerAtMillis = System.currentTimeMillis() + minutesFromNow * 60_000L,
            repeatType = repeatType,
            isEnabled = true,
          )
        )
        showAddDialog = false
      },
    )
  }
}

@Composable
private fun AddReminderDialog(
  onDismiss: () -> Unit,
  onSave: (String, String, Long, String) -> Unit,
) {
  var title by remember { mutableStateOf("") }
  var note by remember { mutableStateOf("") }
  var minutesText by remember { mutableStateOf("15") }
  var repeatType by remember { mutableStateOf("ONCE") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("New Reminder") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Reminder title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("reminder_title_input"),
        )
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text("Note (optional)") },
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = minutesText,
          onValueChange = { minutesText = it.filter { ch -> ch.isDigit() } },
          label = { Text("Minutes from now") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("5m" to "5", "15m" to "15", "30m" to "30", "1h" to "60", "8h" to "480").forEach { (label, valStr) ->
            AssistChip(onClick = { minutesText = valStr }, label = { Text(label) })
          }
        }
        Text("Repeat", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("ONCE", "DAILY", "WEEKLY").forEach { r ->
            FilterChip(selected = repeatType == r, onClick = { repeatType = r }, label = { Text(r) })
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.isNotBlank()) {
            onSave(title.trim(), note.trim(), (minutesText.toLongOrNull() ?: 15L).coerceAtLeast(1L), repeatType)
          }
        },
        modifier = Modifier.testTag("reminder_save_button"),
      ) { Text("Schedule") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    shape = RoundedCornerShape(22.dp),
  )
}
