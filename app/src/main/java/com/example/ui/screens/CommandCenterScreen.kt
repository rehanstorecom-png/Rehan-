package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.*
import com.example.ui.components.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun CommandCenterScreen(
  state: InnerSpaceUiState,
  viewModel: InnerSpaceViewModel,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val data = state.data
  val widgets = state.prefs.enabledDashboardWidgets
  val todayFull = SimpleDateFormat("EEEE, MMM d, yyyy", Locale.US).format(Date())
  val todayDayOfWeek = ((Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1

  val totalTasks = data.tasks.size
  val completedTasks = data.tasks.count { it.isCompleted }
  val pendingTasks = data.tasks.filter { !it.isCompleted }
  val progress = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks.toFloat()

  val nextReminder =
    data.reminders
      .filter { it.isEnabled }
      .minByOrNull { it.triggerAtMillis }

  val todaySlots = data.timetable.filter { it.dayOfWeek == todayDayOfWeek }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // 1. Hero Command Center Banner
    item {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(24.dp)),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_command_hero),
          contentDescription = "My Life Command Center hero banner",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  listOf(
                    Color(0x66070F1C),
                    Color(0xDD070F1C),
                  )
                )
              )
              .padding(18.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              AssistChip(
                onClick = { viewModel.setSettingsOpen(true) },
                label = {
                  Text(
                    text = "Space: ${state.prefs.activeSpaceId.replaceFirstChar { it.uppercase() }}",
                    color = Color.White,
                  )
                },
                leadingIcon = {
                  Icon(
                    Icons.Filled.Shield,
                    contentDescription = "Private space",
                    tint = colors.primary,
                    modifier = Modifier.size(16.dp),
                  )
                },
                colors = AssistChipDefaults.assistChipColors(containerColor = Color(0x88111E33)),
              )
              Text(
                text = todayFull,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFD2E2FF),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                  text = localizedGreeting(state.prefs.language),
                  style = MaterialTheme.typography.labelLarge,
                  color = colors.primary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                  text = "MY LIFE COMMAND CENTER",
                  style = MaterialTheme.typography.headlineSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                  text = "Everything About My Life, In One Place.",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFC5D6F2),
                )
              }
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xAA0E192D),
                modifier = Modifier.padding(2.dp),
              ) {
                Column(
                  modifier = Modifier.padding(10.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  ProgressRing(
                    progress = progress,
                    centerText = "${(progress * 100).toInt()}%",
                    size = 64.dp,
                    strokeWidth = 6.dp,
                  )
                  Spacer(Modifier.height(4.dp))
                  Text(
                    text = "$completedTasks/$totalTasks tasks",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFDDE8FA),
                  )
                }
              }
            }
          }
        }
      }
    }

    // 2. Quick Actions
    if ("QUICK_ACTIONS" in widgets) {
      item {
        val actions = listOf(
          QuickActionItem("Write Diary", Icons.Filled.EditNote, "qa_diary") {
            viewModel.openLifeTab(LifeSubTab.DIARY)
          },
          QuickActionItem("Voice Note", Icons.Filled.Mic, "qa_voice") {
            viewModel.openLifeTab(LifeSubTab.VOICE)
          },
          QuickActionItem("Add Task", Icons.Filled.AddTask, "qa_task") {
            viewModel.openPlanTab(PlanSubTab.TASKS)
          },
          QuickActionItem("Reminder", Icons.Filled.AlarmAdd, "qa_reminder") {
            viewModel.openPlanTab(PlanSubTab.REMINDERS)
          },
          QuickActionItem("Study Timer", Icons.Filled.Timer, "qa_study") {
            viewModel.openStudioTab(StudioSubTab.STUDY)
          },
          QuickActionItem("Assistant", Icons.Filled.AutoAwesome, "qa_assistant") {
            viewModel.selectNav(MainNavDestination.ASSISTANT)
          },
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          items(actions) { action ->
            FilledTonalButton(
              onClick = action.onClick,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.minimumInteractiveComponentSize().testTag(action.tag),
            ) {
              Icon(action.icon, contentDescription = action.label, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(8.dp))
              Text(action.label)
            }
          }
        }
      }
    }

    // 3. Next Reminder Widget
    if ("REMINDER" in widgets) {
      item {
        SpaceCard {
          SectionHeader(
            title = "Next Reminder",
            subtitle = "Alarms & scheduled nudges",
            icon = Icons.Filled.NotificationsActive,
            actionLabel = "All",
            actionTag = "cmd_view_reminders",
            onAction = { viewModel.openPlanTab(PlanSubTab.REMINDERS) },
          )
          Spacer(Modifier.height(12.dp))
          if (nextReminder == null) {
            Text(
              text = "No active reminders. Tap 'All' to create a daily or one-time reminder.",
              style = MaterialTheme.typography.bodyMedium,
              color = colors.onSurfaceVariant,
            )
          } else {
            val timeStr =
              SimpleDateFormat("EEE, MMM d • hh:mm a", Locale.US)
                .format(Date(nextReminder.triggerAtMillis))
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(nextReminder.title, style = MaterialTheme.typography.titleMedium)
                Text(
                  text = "$timeStr • ${nextReminder.repeatType}",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.primary,
                )
              }
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedButton(
                  onClick = { viewModel.snoozeReminder(nextReminder, 10) },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("cmd_snooze_next"),
                ) {
                  Text("Snooze 10m")
                }
                IconButton(
                  onClick = { viewModel.dismissReminder(nextReminder) },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("cmd_dismiss_next"),
                ) {
                  Icon(Icons.Filled.Close, contentDescription = "Dismiss reminder")
                }
              }
            }
          }
        }
      }
    }

    // 4. Daily Tasks Snapshot
    if ("TASKS" in widgets) {
      item {
        SpaceCard {
          SectionHeader(
            title = "Tasks Overview",
            subtitle = "${pendingTasks.size} pending • $completedTasks completed",
            icon = Icons.Filled.Checklist,
            actionLabel = "Planner",
            actionTag = "cmd_open_planner",
            onAction = { viewModel.openPlanTab(PlanSubTab.TASKS) },
          )
          Spacer(Modifier.height(10.dp))
          if (pendingTasks.isEmpty()) {
            Text(
              text = if (totalTasks == 0) "No tasks yet. Add your top priorities for today." else "All tasks completed!",
              style = MaterialTheme.typography.bodyMedium,
              color = colors.onSurfaceVariant,
            )
          } else {
            pendingTasks.take(4).forEach { task ->
              Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Checkbox(
                  checked = task.isCompleted,
                  onCheckedChange = { viewModel.toggleTaskComplete(task) },
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "${task.dateIso} • ${task.priority}${if (task.timeLabel.isNotBlank()) " • ${task.timeLabel}" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }

    // 5. Today's Timetable
    if ("TIMETABLE" in widgets) {
      item {
        SpaceCard {
          SectionHeader(
            title = "Today's Timetable (${dayOfWeekShort(todayDayOfWeek)})",
            subtitle = "${todaySlots.size} blocks scheduled",
            icon = Icons.Filled.CalendarViewWeek,
            actionLabel = "Week",
            actionTag = "cmd_open_timetable",
            onAction = { viewModel.openPlanTab(PlanSubTab.TIMETABLE) },
          )
          Spacer(Modifier.height(10.dp))
          if (todaySlots.isEmpty()) {
            Text(
              text = "No slots for today yet. Map out Study, Work, Creator, or Rest blocks.",
              style = MaterialTheme.typography.bodyMedium,
              color = colors.onSurfaceVariant,
            )
          } else {
            todaySlots.take(4).forEach { slot ->
              Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                AssistChip(
                  onClick = { viewModel.openPlanTab(PlanSubTab.TIMETABLE) },
                  label = { Text("${slot.startTime}–${slot.endTime}") },
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(slot.title, style = MaterialTheme.typography.bodyLarge)
                  Text(slot.category, style = MaterialTheme.typography.labelMedium, color = colors.primary)
                }
              }
            }
          }
        }
      }
    }

    // 6. Active Goals & Current Projects
    if ("GOALS" in widgets || "PROJECTS" in widgets) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if ("GOALS" in widgets) {
            SpaceCard(
              modifier = Modifier.weight(1f),
              onClick = { viewModel.openLifeTab(LifeSubTab.GOALS) },
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Flag, contentDescription = "Active Goals", tint = colors.primary)
                Spacer(Modifier.width(8.dp))
                Text("Active Goals", style = MaterialTheme.typography.titleMedium)
              }
              Spacer(Modifier.height(8.dp))
              val activeGoals = data.goals.filter { !it.isCompleted }
              if (activeGoals.isEmpty()) {
                Text("Set your dreams & milestones", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
              } else {
                activeGoals.take(2).forEach { goal ->
                  Text(goal.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  LinearProgressIndicator(
                    progress = { goal.progressPercent / 100f },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                  )
                }
              }
            }
          }
          if ("PROJECTS" in widgets) {
            SpaceCard(
              modifier = Modifier.weight(1f),
              onClick = { viewModel.openPlanTab(PlanSubTab.PROJECTS) },
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.FolderSpecial, contentDescription = "Projects", tint = colors.secondary)
                Spacer(Modifier.width(8.dp))
                Text("Projects", style = MaterialTheme.typography.titleMedium)
              }
              Spacer(Modifier.height(8.dp))
              val activeProj = data.projects.filter { it.status != "COMPLETED" }
              if (activeProj.isEmpty()) {
                Text("Track projects & subtasks", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
              } else {
                activeProj.take(2).forEach { proj ->
                  Text(proj.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text(proj.status.replace("_", " "), style = MaterialTheme.typography.labelSmall, color = colors.secondary)
                  Spacer(Modifier.height(4.dp))
                }
              }
            }
          }
        }
      }
    }

    // 7. Recent Diary Entries
    if ("DIARY" in widgets) {
      item {
        SpaceCard {
          SectionHeader(
            title = "Recent Diary Entries",
            subtitle = "${data.diary.size} private entries stored locally",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            actionLabel = "Write",
            actionTag = "cmd_open_diary",
            onAction = { viewModel.openLifeTab(LifeSubTab.DIARY) },
          )
          Spacer(Modifier.height(10.dp))
          if (data.diary.isEmpty()) {
            Text(
              text = "Your personal thoughts stay 100% private on this device.",
              style = MaterialTheme.typography.bodyMedium,
              color = colors.onSurfaceVariant,
            )
          } else {
            data.diary.take(2).forEach { entry ->
              Surface(
                onClick = { viewModel.openLifeTab(LifeSubTab.DIARY) },
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text(entry.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(entry.dateIso, style = MaterialTheme.typography.labelSmall, color = colors.primary)
                  }
                  Spacer(Modifier.height(2.dp))
                  Text(entry.content, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
              }
            }
          }
        }
      }
    }

    // 8. Content Creation Schedule
    if ("CREATOR" in widgets) {
      item {
        SpaceCard {
          SectionHeader(
            title = "Content Creation Schedule",
            subtitle = "YouTube, IG, TikTok, FB, WhatsApp",
            icon = Icons.Filled.VideoLibrary,
            actionLabel = "Studio",
            actionTag = "cmd_open_creator",
            onAction = { viewModel.openStudioTab(StudioSubTab.CREATOR) },
          )
          Spacer(Modifier.height(10.dp))
          val activeContent = data.contentItems.filter { it.stage != "PUBLISHED" }
          if (activeContent.isEmpty()) {
            Text(
              text = "No upcoming shoots or posts. Open Studio to plan your next upload.",
              style = MaterialTheme.typography.bodyMedium,
              color = colors.onSurfaceVariant,
            )
          } else {
            activeContent.take(3).forEach { item ->
              Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(item.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text(
                    text = "${item.platform} • ${item.assetType}${if (item.scheduledDateIso.isNotBlank()) " • ${item.scheduledDateIso}" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                  )
                }
                AssistChip(onClick = { viewModel.advanceContentStage(item) }, label = { Text(item.stage) })
              }
            }
          }
        }
      }
    }
  }
}

private data class QuickActionItem(
  val label: String,
  val icon: ImageVector,
  val tag: String,
  val onClick: () -> Unit,
)
