package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.DiaryEntry
import com.example.ui.InnerSpaceUiState
import com.example.ui.InnerSpaceViewModel
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.SpaceCard

@Composable
fun DiaryScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf("ALL") }
  var favoritesOnly by remember { mutableStateOf(false) }

  var editingEntry by remember { mutableStateOf<DiaryEntry?>(null) }
  var showComposer by remember { mutableStateOf(false) }

  // Auto-saved draft state seeded from DataStore
  var draftTitle by remember(state.prefs.diaryDraftTitle) { mutableStateOf(state.prefs.diaryDraftTitle) }
  var draftContent by remember(state.prefs.diaryDraftContent) { mutableStateOf(state.prefs.diaryDraftContent) }
  var draftCategory by remember(state.prefs.diaryDraftCategory) { mutableStateOf(state.prefs.diaryDraftCategory) }
  var draftMood by remember { mutableStateOf("Calm") }

  val filtered =
    state.data.diary.filter { entry ->
      val matchesCat = selectedCategory == "ALL" || entry.category == selectedCategory
      val matchesFav = !favoritesOnly || entry.isFavorite
      val matchesSearch =
        searchQuery.isBlank() ||
          entry.title.contains(searchQuery, ignoreCase = true) ||
          entry.content.contains(searchQuery, ignoreCase = true) ||
          entry.category.contains(searchQuery, ignoreCase = true)
      matchesCat && matchesFav && matchesSearch
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Quick Composer with Auto-Saved Draft
    item {
      SpaceCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Personal Diary", style = MaterialTheme.typography.titleLarge)
            Text(
              "Private local notes • Drafts auto-save as you type",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          FilledTonalButton(
            onClick = {
              editingEntry = null
              showComposer = !showComposer
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("diary_toggle_composer"),
          ) {
            Icon(Icons.Filled.EditNote, contentDescription = "Compose diary note")
            Spacer(Modifier.width(6.dp))
            Text(if (showComposer) "Hide" else "Write")
          }
        }

        if (showComposer || draftTitle.isNotBlank() || draftContent.isNotBlank()) {
          Spacer(Modifier.height(10.dp))
          OutlinedTextField(
            value = draftTitle,
            onValueChange = {
              draftTitle = it
              viewModel.saveDiaryDraft(it, draftContent, draftCategory)
            },
            label = { Text("Entry title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("diary_draft_title"),
          )
          Spacer(Modifier.height(8.dp))
          OutlinedTextField(
            value = draftContent,
            onValueChange = {
              draftContent = it
              viewModel.saveDiaryDraft(draftTitle, it, draftCategory)
            },
            label = { Text("Write your thoughts, feelings, experiences, or ideas...") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth().testTag("diary_draft_content"),
          )
          Spacer(Modifier.height(8.dp))
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            state.prefs.customCategories.forEach { cat ->
              FilterChip(
                selected = draftCategory == cat,
                onClick = {
                  draftCategory = cat
                  viewModel.saveDiaryDraft(draftTitle, draftContent, cat)
                },
                label = { Text(cat) },
              )
            }
          }
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf("Calm", "Grateful", "Focused", "Reflective", "Inspired").forEach { m ->
              FilterChip(selected = draftMood == m, onClick = { draftMood = m }, label = { Text(m) })
            }
          }
          Spacer(Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = if (draftTitle.isNotBlank() || draftContent.isNotBlank()) "Draft auto-saved locally" else "",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Button(
              onClick = {
                if (draftTitle.isNotBlank() || draftContent.isNotBlank()) {
                  viewModel.saveDiaryEntry(
                    DiaryEntry(
                      title = draftTitle.ifBlank { "Untitled Note" },
                      content = draftContent.trim(),
                      category = draftCategory,
                      mood = draftMood,
                      dateIso = viewModel.todayIso(),
                    ),
                    clearDraft = true,
                  )
                  draftTitle = ""
                  draftContent = ""
                  showComposer = false
                }
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("diary_save_entry"),
            ) {
              Text("Save Entry")
            }
          }
        }
      }
    }

    // Search & Filters
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          label = { Text("Search diary entries...") },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search diary") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("diary_search_input"),
        )
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          FilterChip(
            selected = favoritesOnly,
            onClick = { favoritesOnly = !favoritesOnly },
            label = { Text("Favorites") },
            leadingIcon = { Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp)) },
          )
          FilterChip(
            selected = selectedCategory == "ALL",
            onClick = { selectedCategory = "ALL" },
            label = { Text("All") },
          )
          state.prefs.customCategories.forEach { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = cat },
              label = { Text(cat) },
            )
          }
        }
      }
    }

    if (filtered.isEmpty()) {
      item {
        EmptyStateBanner(
          icon = Icons.AutoMirrored.Filled.MenuBook,
          title = "Your diary is quiet",
          hint = "Capture thoughts, gratitude, ideas, and reflections privately on-device.",
          actionLabel = "Write Entry",
          onAction = { showComposer = true },
        )
      }
    } else {
      items(filtered, key = { it.id }) { entry ->
        SpaceCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(entry.title, style = MaterialTheme.typography.titleMedium)
              Text(
                "${entry.dateIso} • ${entry.category} • ${entry.mood}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Row {
              IconButton(onClick = { viewModel.toggleDiaryFavorite(entry) }) {
                Icon(
                  imageVector = if (entry.isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                  contentDescription = "Toggle favorite",
                  tint = if (entry.isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              IconButton(onClick = { editingEntry = entry }) {
                Icon(Icons.Filled.Edit, contentDescription = "Edit diary entry")
              }
              IconButton(onClick = { viewModel.deleteDiaryEntry(entry) }) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete diary entry")
              }
            }
          }
          Spacer(Modifier.height(6.dp))
          Text(entry.content, style = MaterialTheme.typography.bodyMedium)
        }
      }
    }
  }

  editingEntry?.let { entry ->
    var title by remember(entry.id) { mutableStateOf(entry.title) }
    var content by remember(entry.id) { mutableStateOf(entry.content) }
    var category by remember(entry.id) { mutableStateOf(entry.category) }
    AlertDialog(
      onDismissRequest = { editingEntry = null },
      title = { Text("Edit Diary Entry") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
          OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Content") }, minLines = 4)
          Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            state.prefs.customCategories.forEach { cat ->
              FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
            }
          }
        }
      },
      confirmButton = {
        Button(onClick = {
          viewModel.saveDiaryEntry(entry.copy(title = title.trim(), content = content.trim(), category = category), clearDraft = false)
          editingEntry = null
        }) { Text("Update") }
      },
      dismissButton = { TextButton(onClick = { editingEntry = null }) { Text("Cancel") } },
      shape = RoundedCornerShape(22.dp),
    )
  }
}
