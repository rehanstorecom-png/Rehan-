package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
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
import com.example.data.local.*
import com.example.ui.InnerSpaceUiState
import com.example.ui.InnerSpaceViewModel
import com.example.ui.components.SpaceCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsVaultScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
  onClose: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var newSpaceName by remember { mutableStateOf("") }
  var newCategory by remember { mutableStateOf("") }
  var newRoutine by remember { mutableStateOf("") }
  var confirmDeleteAll by remember { mutableStateOf(false) }

  val exportLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
      if (uri != null) {
        scope.launch {
          val json = viewModel.buildExportJson()
          val ok =
            withContext(Dispatchers.IO) {
              runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                  out.write(json.toByteArray(Charsets.UTF_8))
                }
              }.isSuccess
            }
          viewModel.showMessage(if (ok) "Backup exported as JSON." else "Failed to write JSON file.")
        }
      }
    }

  val importLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        scope.launch {
          val json =
            withContext(Dispatchers.IO) {
              runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
              }.getOrNull()
            }
          if (json != null) viewModel.importBackupJson(json)
          else viewModel.showMessage("Could not read selected backup file.")
        }
      }
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Personalize & Security Vault", style = MaterialTheme.typography.headlineSmall)
        IconButton(onClick = onClose, modifier = Modifier.minimumInteractiveComponentSize()) {
          Icon(Icons.Filled.Close, contentDescription = "Close settings")
        }
      }
    }

    // Separate User Data / Local Spaces
    item {
      SpaceCard {
        Text("Local Private Spaces (Separate User Data)", style = MaterialTheme.typography.titleMedium)
        Text(
          "Each space stores isolated diary, tasks, finance, and goals locally.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          state.prefs.availableSpaces.forEach { sp ->
            FilterChip(
              selected = state.prefs.activeSpaceId == sp,
              onClick = { viewModel.switchSpace(sp) },
              label = { Text(sp.replaceFirstChar { it.uppercase() }) },
            )
          }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          OutlinedTextField(
            value = newSpaceName,
            onValueChange = { newSpaceName = it },
            label = { Text("Create new space") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          Button(onClick = {
            if (newSpaceName.isNotBlank()) {
              viewModel.createSpace(newSpaceName)
              newSpaceName = ""
            }
          }) { Text("Add") }
        }
      }
    }

    // Theme, Accent, Font Size, Language
    item {
      SpaceCard {
        Text("Appearance & Language", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Text("Theme Preset", style = MaterialTheme.typography.labelMedium)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          AppThemePreset.entries.forEach { preset ->
            FilterChip(
              selected = state.prefs.themePreset == preset,
              onClick = { viewModel.setThemePreset(preset) },
              label = { Text(preset.label) },
              modifier = Modifier.testTag("theme_${preset.name.lowercase()}"),
            )
          }
        }
        Spacer(Modifier.height(6.dp))
        Text("Accent Color", style = MaterialTheme.typography.labelMedium)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          AccentChoice.entries.forEach { acc ->
            FilterChip(
              selected = state.prefs.accentChoice == acc,
              onClick = { viewModel.setAccentChoice(acc) },
              label = { Text(acc.label) },
            )
          }
        }
        Spacer(Modifier.height(6.dp))
        Text("Font Size", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          FontSizeChoice.entries.forEach { f ->
            FilterChip(
              selected = state.prefs.fontSize == f,
              onClick = { viewModel.setFontSize(f) },
              label = { Text(f.label) },
            )
          }
        }
        Spacer(Modifier.height(6.dp))
        Text("Language", style = MaterialTheme.typography.labelMedium)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          AppLanguage.entries.forEach { lang ->
            FilterChip(
              selected = state.prefs.language == lang,
              onClick = { viewModel.setLanguage(lang) },
              label = { Text(lang.nativeLabel) },
            )
          }
        }
      }
    }

    // Custom Categories, Routines & Dashboard Customization
    item {
      SpaceCard {
        Text("Custom Categories, Routines & Dashboard", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          OutlinedTextField(
            value = newCategory,
            onValueChange = { newCategory = it },
            label = { Text("Add diary category") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          Button(onClick = {
            viewModel.addCustomCategory(newCategory)
            newCategory = ""
          }) { Text("Add") }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          OutlinedTextField(
            value = newRoutine,
            onValueChange = { newRoutine = it },
            label = { Text("Add custom routine") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          Button(onClick = {
            viewModel.addCustomRoutine(newRoutine)
            newRoutine = ""
          }) { Text("Add") }
        }
        Spacer(Modifier.height(10.dp))
        Text("Command Center Widgets", style = MaterialTheme.typography.labelMedium)
        val widgetLabels = listOf(
          "QUICK_ACTIONS" to "Quick Actions",
          "REMINDER" to "Next Reminder",
          "TASKS" to "Tasks Overview",
          "TIMETABLE" to "Today's Timetable",
          "GOALS" to "Active Goals",
          "PROJECTS" to "Projects",
          "DIARY" to "Recent Diary",
          "CREATOR" to "Content Schedule",
        )
        widgetLabels.forEach { (key, label) ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Switch(
              checked = key in state.prefs.enabledDashboardWidgets,
              onCheckedChange = { viewModel.toggleDashboardWidget(key) },
            )
          }
        }
      }
    }

    // JSON Export / Import / Delete All Data
    item {
      SpaceCard {
        Text("Security & Data Backup (Local-First)", style = MaterialTheme.typography.titleMedium)
        Text(
          "Your personal records never leave your device unless you export a JSON backup.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = { exportLauncher.launch("my_inner_space_${state.prefs.activeSpaceId}_backup.json") },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("vault_export_json"),
          ) {
            Icon(Icons.Filled.Download, contentDescription = "Export JSON")
            Spacer(Modifier.width(6.dp))
            Text("Export JSON")
          }
          OutlinedButton(
            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("vault_import_json"),
          ) {
            Icon(Icons.Filled.Upload, contentDescription = "Import JSON")
            Spacer(Modifier.width(6.dp))
            Text("Import JSON")
          }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = { viewModel.deleteCurrentSpaceData() },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) {
            Text("Clear Space")
          }
          Button(
            onClick = { confirmDeleteAll = true },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("vault_delete_all"),
          ) {
            Text("Delete All Data")
          }
        }
      }
    }

    // Honest Capability & Setup Matrix
    item {
      SpaceCard {
        Text("Honest Offline & Permission Guide", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Text(
          "• 100% Offline (No permissions): Diary, Planner, Timetable, Content Creator, Study Manager & Timer, Habits, Goals, Projects, Personal Finance, Local Rule-Based Assistant, and JSON Export/Import.\n" +
            "• Requires Device Permissions: Voice Notes (Microphone permission) and Reminder Alerts (Notifications permission on Android 13+; subject to Android Doze battery rules).\n" +
            "• Optional Device Service: Voice Speech-to-Text uses Android SpeechRecognizer when provided by your OS.\n" +
            "• Cloud Sync / Gmail Sign-In: Intentionally omitted to avoid paid servers or fake login; external OAuth client IDs and backend storage are required if you add cloud sync later.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }

  if (confirmDeleteAll) {
    AlertDialog(
      onDismissRequest = { confirmDeleteAll = false },
      title = { Text("Delete All Personal Data?") },
      text = { Text("This permanently deletes all local diary entries, voice note links, tasks, reminders, timetable, study items, habits, goals, projects, and finance records.") },
      confirmButton = {
        Button(
          onClick = {
            viewModel.deleteAllPersonalData()
            confirmDeleteAll = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        ) { Text("Delete Everything") }
      },
      dismissButton = { TextButton(onClick = { confirmDeleteAll = false }) { Text("Cancel") } },
      shape = RoundedCornerShape(22.dp),
    )
  }
}
