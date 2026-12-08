package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diary_entries")
data class DiaryEntry(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val spaceId: String = "personal",
  val title: String,
  val content: String,
  val category: String = "Reflection",
  val mood: String = "Calm",
  val dateIso: String,
  val isFavorite: Boolean = false,
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "voice_notes")
data class VoiceNote(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val spaceId: String = "personal",
  val title: String,
  val filePath: String,
  val durationMs: Long,
  val transcript: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "planner_tasks")
data class PlannerTask(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val spaceId: String = "personal",
  val title: String,
  val notes: String = "",
  val dateIso: String,
  val timeLabel: String = "",
  val deadlineIso: String = "",
  val priority: String = "MEDIUM", // LOW, MEDIUM, HIGH, URGENT
  val repeatRule: String = "NONE", // NONE, DAILY, WEEKLY
  val isCompleted: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "reminders")
data class ReminderItem(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val spaceId: String = "personal",
  val title: String,
  val note: String = "",
  val triggerAtMillis: Long,
  val repeatType: String = "ONCE", // ONCE, DAILY, WEEKLY
  val isEnabled: Boolean = true,
  val isSnoozed: Boolean = false,
)

@Entity(tableName = "timetable_slots")
data class TimetableSlot(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val spaceId: String = "personal",
  val dayOfWeek: Int, // 1 = Monday .. 7 = Sunday
  val startTime: String,
  val endTime: String,
  val title: String,
  val category: String = "STUDY", // STUDY, WORK, CONTENT, EXERCISE, REST, CUSTOM
  val notes: String = "",
)

@Entity(tableName = "content_items")
data class ContentItem(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val spaceId: String = "personal",
  val title: String,
  val platform: String = "YOUTUBE", // YOUTUBE, FACEBOOK, INSTAGRAM, TIKTOK, WHATSAPP
  val stage: String = "IDEA", // IDEA, SCRIPTING, SHOOTING, EDITING, DESIGN, SCHEDULED, PUBLISHED
  val scheduledDateIso: String = "",
  val scriptNotes: String = "",
  val assetType: String = "Video", // Video, Script, Thumbnail, Poster, Post
)

@Entity(tableName = "study_items")
data class StudyItem(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val spaceId: String = "personal",
  val subject: String,
  val chapter: String,
  val itemType: String = "CHAPTER", // CHAPTER, HOMEWORK, ASSIGNMENT, EXAM_PREP, REVISION
  val dueDateIso: String = "",
  val progressPercent: Int = 0,
  val isCompleted: Boolean = false,
  val notes: String = "",
)

@Entity(tableName = "habits")
data class HabitItem(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val spaceId: String = "personal",
  val title: String,
  val category: String = "READING", // READING, LEARNING, WALKING, EXERCISE, WATER, SLEEP, BREAKS, CUSTOM
  val targetLabel: String = "Daily",
  val streakCount: Int = 0,
  val lastCheckedDateIso: String = "",
  val totalCheckIns: Int = 0,
)

@Entity(tableName = "goals")
data class GoalItem(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val spaceId: String = "personal",
  val title: String,
  val horizon: String = "SHORT_TERM", // SHORT_TERM, LONG_TERM
  val domain: String = "PERSONAL_DEV", // EDUCATION, CAREER, BUSINESS, FINANCIAL, PERSONAL_DEV
  val targetDateIso: String = "",
  val progressPercent: Int = 0,
  val milestonesText: String = "",
  val isCompleted: Boolean = false,
)

@Entity(tableName = "projects")
data class ProjectItem(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val spaceId: String = "personal",
  val title: String,
  val description: String = "",
  val deadlineIso: String = "",
  val status: String = "TODO", // TODO, IN_PROGRESS, COMPLETED, ON_HOLD
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "project_tasks")
data class ProjectTask(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val projectId: Long,
  val spaceId: String = "personal",
  val title: String,
  val isDone: Boolean = false,
)

@Entity(tableName = "finance_entries")
data class FinanceEntry(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val spaceId: String = "personal",
  val title: String,
  val amount: Double,
  val entryType: String = "EXPENSE", // INCOME, EXPENSE, SAVINGS
  val category: String = "General",
  val dateIso: String,
  val notes: String = "",
)

@Entity(tableName = "assistant_messages")
data class AssistantMessage(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val spaceId: String = "personal",
  val isUser: Boolean,
  val text: String,
  val languageTag: String = "ENGLISH",
  val createdAt: Long = System.currentTimeMillis(),
)
