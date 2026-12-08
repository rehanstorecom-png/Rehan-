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
import com.example.data.local.ContentItem
import com.example.ui.InnerSpaceUiState
import com.example.ui.InnerSpaceViewModel
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.SpaceCard

@Composable
fun ContentCreatorScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
) {
  var viewMode by remember { mutableStateOf("PIPELINE") } // PIPELINE or CALENDAR
  var platformFilter by remember { mutableStateOf("ALL") }
  var showDialog by remember { mutableStateOf(false) }
  var editingItem by remember { mutableStateOf<ContentItem?>(null) }

  val filtered =
    if (platformFilter == "ALL") state.data.contentItems
    else state.data.contentItems.filter { it.platform == platformFilter }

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
            Text("Content Creator Manager", style = MaterialTheme.typography.titleLarge)
            Text(
              "Ideas, Scripts, Shooting, Editing, Thumbnails & Social Uploads",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Button(
            onClick = {
              editingItem = null
              showDialog = true
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("creator_add_button"),
          ) {
            Icon(Icons.Filled.VideoCall, contentDescription = "New content")
            Spacer(Modifier.width(6.dp))
            Text("New")
          }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          FilterChip(
            selected = viewMode == "PIPELINE",
            onClick = { viewMode = "PIPELINE" },
            label = { Text("Pipeline") },
          )
          FilterChip(
            selected = viewMode == "CALENDAR",
            onClick = { viewMode = "CALENDAR" },
            label = { Text("Content Calendar") },
          )
        }
        Spacer(Modifier.height(6.dp))
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("ALL", "YOUTUBE", "FACEBOOK", "INSTAGRAM", "TIKTOK", "WHATSAPP").forEach { p ->
            FilterChip(
              selected = platformFilter == p,
              onClick = { platformFilter = p },
              label = { Text(p) },
            )
          }
        }
      }
    }

    if (filtered.isEmpty()) {
      item {
        EmptyStateBanner(
          icon = Icons.Filled.VideoLibrary,
          title = "No creator items yet",
          hint = "Plan video ideas, scripts, thumbnails, posters, and posts across YouTube, IG, TikTok, FB & WhatsApp.",
          actionLabel = "Add Content Item",
          onAction = {
            editingItem = null
            showDialog = true
          },
        )
      }
    } else if (viewMode == "CALENDAR") {
      val grouped = filtered.groupBy { it.scheduledDateIso.ifBlank { "Unscheduled" } }
      grouped.forEach { (dateKey, dayItems) ->
        item {
          Text(
            text = dateKey,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 6.dp),
          )
        }
        items(dayItems, key = { it.id }) { item ->
          ContentItemCard(
            item = item,
            onAdvance = { viewModel.advanceContentStage(item) },
            onEdit = {
              editingItem = item
              showDialog = true
            },
            onDelete = { viewModel.deleteContentItem(item) },
          )
        }
      }
    } else {
      items(filtered, key = { it.id }) { item ->
        ContentItemCard(
          item = item,
          onAdvance = { viewModel.advanceContentStage(item) },
          onEdit = {
            editingItem = item
            showDialog = true
          },
          onDelete = { viewModel.deleteContentItem(item) },
        )
      }
    }
  }

  if (showDialog) {
    ContentEditorDialog(
      initial = editingItem,
      defaultDate = viewModel.todayIso(),
      onDismiss = { showDialog = false },
      onSave = {
        viewModel.saveContentItem(it)
        showDialog = false
      },
    )
  }
}

@Composable
private fun ContentItemCard(
  item: ContentItem,
  onAdvance: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  SpaceCard {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Top,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(item.title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          AssistChip(onClick = {}, label = { Text(item.platform) })
          AssistChip(onClick = {}, label = { Text(item.assetType) })
          if (item.scheduledDateIso.isNotBlank()) {
            AssistChip(onClick = {}, label = { Text(item.scheduledDateIso) })
          }
        }
        if (item.scriptNotes.isNotBlank()) {
          Spacer(Modifier.height(4.dp))
          Text(item.scriptNotes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
      Column(horizontalAlignment = Alignment.End) {
        FilledTonalButton(onClick = onAdvance, modifier = Modifier.minimumInteractiveComponentSize()) {
          Text(item.stage)
        }
        Row {
          IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "Edit content") }
          IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "Delete content") }
        }
      }
    }
  }
}

@Composable
private fun ContentEditorDialog(
  initial: ContentItem?,
  defaultDate: String,
  onDismiss: () -> Unit,
  onSave: (ContentItem) -> Unit,
) {
  var title by remember { mutableStateOf(initial?.title ?: "") }
  var platform by remember { mutableStateOf(initial?.platform ?: "YOUTUBE") }
  var stage by remember { mutableStateOf(initial?.stage ?: "IDEA") }
  var assetType by remember { mutableStateOf(initial?.assetType ?: "Video") }
  var scheduledDate by remember { mutableStateOf(initial?.scheduledDateIso ?: defaultDate) }
  var scriptNotes by remember { mutableStateOf(initial?.scriptNotes ?: "") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "New Creator Item" else "Edit Creator Item") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Title / Topic") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("creator_title_input"),
        )
        Text("Platform", style = MaterialTheme.typography.labelMedium)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("YOUTUBE", "FACEBOOK", "INSTAGRAM", "TIKTOK", "WHATSAPP").forEach { p ->
            FilterChip(selected = platform == p, onClick = { platform = p }, label = { Text(p) })
          }
        }
        Text("Asset Type", style = MaterialTheme.typography.labelMedium)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("Video", "Script", "Thumbnail", "Poster", "Post").forEach { a ->
            FilterChip(selected = assetType == a, onClick = { assetType = a }, label = { Text(a) })
          }
        }
        Text("Stage", style = MaterialTheme.typography.labelMedium)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("IDEA", "SCRIPTING", "SHOOTING", "EDITING", "DESIGN", "SCHEDULED", "PUBLISHED").forEach { s ->
            FilterChip(selected = stage == s, onClick = { stage = s }, label = { Text(s) })
          }
        }
        OutlinedTextField(
          value = scheduledDate,
          onValueChange = { scheduledDate = it },
          label = { Text("Publish Date (YYYY-MM-DD)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = scriptNotes,
          onValueChange = { scriptNotes = it },
          label = { Text("Script / Design notes") },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (title.isNotBlank()) {
            onSave(
              (initial ?: ContentItem(title = title.trim())).copy(
                title = title.trim(),
                platform = platform,
                stage = stage,
                assetType = assetType,
                scheduledDateIso = scheduledDate.trim(),
                scriptNotes = scriptNotes.trim(),
              )
            )
          }
        },
        modifier = Modifier.testTag("creator_save_button"),
      ) { Text("Save") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    shape = RoundedCornerShape(22.dp),
  )
}
