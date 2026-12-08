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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.local.ProjectItem
import com.example.data.local.ProjectTask
import com.example.ui.InnerSpaceUiState
import com.example.ui.InnerSpaceViewModel
import com.example.ui.components.EmptyStateBanner
import com.example.ui.components.SpaceCard

@Composable
fun ProjectsScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
) {
  var filterStatus by remember { mutableStateOf("ALL") }
  var showDialog by remember { mutableStateOf(false) }
  var editingProject by remember { mutableStateOf<ProjectItem?>(null) }
  var addingSubtaskForId by remember { mutableStateOf<Long?>(null) }

  val tasksByProject = state.data.projectTasks.groupBy { it.projectId }
  val projects =
    if (filterStatus == "ALL") state.data.projects
    else state.data.projects.filter { it.status == filterStatus }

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
            Text("Project Manager", style = MaterialTheme.typography.titleLarge)
            Text(
              "To Do • In Progress • Completed • On Hold",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Button(
            onClick = {
              editingProject = null
              showDialog = true
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("project_add_button"),
          ) {
            Icon(Icons.Filled.CreateNewFolder, contentDescription = "New project")
            Spacer(Modifier.width(6.dp))
            Text("New")
          }
        }
        Spacer(Modifier.height(10.dp))
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("ALL", "TODO", "IN_PROGRESS", "COMPLETED", "ON_HOLD").forEach { st ->
            FilterChip(
              selected = filterStatus == st,
              onClick = { filterStatus = st },
              label = { Text(st.replace("_", " ")) },
            )
          }
        }
      }
    }

    if (projects.isEmpty()) {
      item {
        EmptyStateBanner(
          icon = Icons.Filled.FolderSpecial,
          title = "No projects yet",
          hint = "Create a personal or work project, set a deadline, and track subtasks.",
          actionLabel = "Create Project",
          onAction = {
            editingProject = null
            showDialog = true
          },
        )
      }
    } else {
      items(projects, key = { it.id }) { project ->
        val subtasks = tasksByProject[project.id].orEmpty()
        val doneCount = subtasks.count { it.isDone }
        val progress = if (subtasks.isEmpty()) {
          if (project.status == "COMPLETED") 1f else 0f
        } else {
          doneCount.toFloat() / subtasks.size
        }
        SpaceCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(project.title, style = MaterialTheme.typography.titleMedium)
              if (project.description.isNotBlank()) {
                Text(project.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Spacer(Modifier.height(6.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AssistChip(onClick = {}, label = { Text(project.status.replace("_", " ")) })
                if (project.deadlineIso.isNotBlank()) {
                  AssistChip(onClick = {}, label = { Text("Due ${project.deadlineIso}") })
                }
              }
            }
            Row {
              IconButton(
                onClick = {
                  editingProject = project
                  showDialog = true
                },
              ) { Icon(Icons.Filled.Edit, contentDescription = "Edit project") }
              IconButton(onClick = { viewModel.deleteProject(project) }) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete project")
              }
            }
          }

          Spacer(Modifier.height(8.dp))
          LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
          Text(
            text = if (subtasks.isEmpty()) "${(progress * 100).toInt()}%" else "$doneCount/${subtasks.size} tasks completed",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 4.dp),
          )

          subtasks.forEach { st ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Checkbox(checked = st.isDone, onCheckedChange = { viewModel.toggleProjectTask(st) })
              Text(
                text = st.title,
                modifier = Modifier.weight(1f),
                textDecoration = if (st.isDone) TextDecoration.LineThrough else TextDecoration.None,
              )
              IconButton(onClick = { viewModel.deleteProjectTask(st) }) {
                Icon(Icons.Filled.Close, contentDescription = "Remove subtask", modifier = Modifier.size(16.dp))
              }
            }
          }

          TextButton(
            onClick = { addingSubtaskForId = project.id },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(Icons.Filled.Add, contentDescription = "Add project task", modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Add Project Task")
          }
        }
      }
    }
  }

  if (showDialog) {
    ProjectEditorDialog(
      initial = editingProject,
      onDismiss = { showDialog = false },
      onSave = {
        viewModel.saveProject(it)
        showDialog = false
      },
    )
  }

  addingSubtaskForId?.let { projId ->
    var subTitle by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { addingSubtaskForId = null },
      title = { Text("Add Project Task") },
      text = {
        OutlinedTextField(
          value = subTitle,
          onValueChange = { subTitle = it },
          label = { Text("Task name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(onClick = {
          if (subTitle.isNotBlank()) {
            viewModel.saveProjectTask(ProjectTask(projectId = projId, title = subTitle.trim()))
            addingSubtaskForId = null
          }
        }) { Text("Add") }
      },
      dismissButton = { TextButton(onClick = { addingSubtaskForId = null }) { Text("Cancel") } },
    )
  }
}

@Composable
private fun ProjectEditorDialog(
  initial: ProjectItem?,
  onDismiss: () -> Unit,
  onSave: (ProjectItem) -> Unit,
) {
  var title by remember { mutableStateOf(initial?.title ?: "") }
  var description by remember { mutableStateOf(initial?.description ?: "") }
  var deadlineIso by remember { mutableStateOf(initial?.deadlineIso ?: "") }
  var status by remember { mutableStateOf(initial?.status ?: "TODO") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "New Project" else "Edit Project") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Project title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("Description") },
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = deadlineIso,
          onValueChange = { deadlineIso = it },
          label = { Text("Deadline (YYYY-MM-DD)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("TODO", "IN_PROGRESS", "COMPLETED", "ON_HOLD").forEach { st ->
            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.replace("_", " ")) })
          }
        }
      }
    },
    confirmButton = {
      Button(onClick = {
        if (title.isNotBlank()) {
          onSave(
            (initial ?: ProjectItem(title = title.trim())).copy(
              title = title.trim(),
              description = description.trim(),
              deadlineIso = deadlineIso.trim(),
              status = status,
            )
          )
        }
      }) { Text("Save") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    shape = RoundedCornerShape(22.dp),
  )
}
