package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface InnerSpaceDao {
  // Diary
  @Query("SELECT * FROM diary_entries WHERE spaceId = :spaceId ORDER BY isFavorite DESC, updatedAt DESC")
  fun observeDiary(spaceId: String): Flow<List<DiaryEntry>>

  @Query("SELECT * FROM diary_entries WHERE spaceId = :spaceId")
  suspend fun getDiaryOnce(spaceId: String): List<DiaryEntry>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertDiary(entry: DiaryEntry): Long

  @Delete suspend fun deleteDiary(entry: DiaryEntry)

  // Voice Notes
  @Query("SELECT * FROM voice_notes WHERE spaceId = :spaceId ORDER BY createdAt DESC")
  fun observeVoiceNotes(spaceId: String): Flow<List<VoiceNote>>

  @Query("SELECT * FROM voice_notes WHERE spaceId = :spaceId")
  suspend fun getVoiceNotesOnce(spaceId: String): List<VoiceNote>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertVoiceNote(note: VoiceNote): Long

  @Delete suspend fun deleteVoiceNote(note: VoiceNote)

  // Planner Tasks
  @Query("SELECT * FROM planner_tasks WHERE spaceId = :spaceId ORDER BY isCompleted ASC, dateIso ASC, createdAt DESC")
  fun observeTasks(spaceId: String): Flow<List<PlannerTask>>

  @Query("SELECT * FROM planner_tasks WHERE spaceId = :spaceId")
  suspend fun getTasksOnce(spaceId: String): List<PlannerTask>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertTask(task: PlannerTask): Long

  @Delete suspend fun deleteTask(task: PlannerTask)

  // Reminders
  @Query("SELECT * FROM reminders WHERE spaceId = :spaceId ORDER BY isEnabled DESC, triggerAtMillis ASC")
  fun observeReminders(spaceId: String): Flow<List<ReminderItem>>

  @Query("SELECT * FROM reminders WHERE spaceId = :spaceId")
  suspend fun getRemindersOnce(spaceId: String): List<ReminderItem>

  @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
  suspend fun getReminderById(id: Long): ReminderItem?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertReminder(item: ReminderItem): Long

  @Delete suspend fun deleteReminder(item: ReminderItem)

  // Timetable
  @Query("SELECT * FROM timetable_slots WHERE spaceId = :spaceId ORDER BY dayOfWeek ASC, startTime ASC")
  fun observeTimetable(spaceId: String): Flow<List<TimetableSlot>>

  @Query("SELECT * FROM timetable_slots WHERE spaceId = :spaceId")
  suspend fun getTimetableOnce(spaceId: String): List<TimetableSlot>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertTimetableSlot(slot: TimetableSlot): Long

  @Delete suspend fun deleteTimetableSlot(slot: TimetableSlot)

  // Content Creator
  @Query("SELECT * FROM content_items WHERE spaceId = :spaceId ORDER BY scheduledDateIso ASC, id DESC")
  fun observeContentItems(spaceId: String): Flow<List<ContentItem>>

  @Query("SELECT * FROM content_items WHERE spaceId = :spaceId")
  suspend fun getContentItemsOnce(spaceId: String): List<ContentItem>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertContentItem(item: ContentItem): Long

  @Delete suspend fun deleteContentItem(item: ContentItem)

  // Study Manager
  @Query("SELECT * FROM study_items WHERE spaceId = :spaceId ORDER BY isCompleted ASC, dueDateIso ASC, id DESC")
  fun observeStudyItems(spaceId: String): Flow<List<StudyItem>>

  @Query("SELECT * FROM study_items WHERE spaceId = :spaceId")
  suspend fun getStudyItemsOnce(spaceId: String): List<StudyItem>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertStudyItem(item: StudyItem): Long

  @Delete suspend fun deleteStudyItem(item: StudyItem)

  // Habits
  @Query("SELECT * FROM habits WHERE spaceId = :spaceId ORDER BY id DESC")
  fun observeHabits(spaceId: String): Flow<List<HabitItem>>

  @Query("SELECT * FROM habits WHERE spaceId = :spaceId")
  suspend fun getHabitsOnce(spaceId: String): List<HabitItem>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertHabit(item: HabitItem): Long

  @Delete suspend fun deleteHabit(item: HabitItem)

  // Goals
  @Query("SELECT * FROM goals WHERE spaceId = :spaceId ORDER BY isCompleted ASC, id DESC")
  fun observeGoals(spaceId: String): Flow<List<GoalItem>>

  @Query("SELECT * FROM goals WHERE spaceId = :spaceId")
  suspend fun getGoalsOnce(spaceId: String): List<GoalItem>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertGoal(item: GoalItem): Long

  @Delete suspend fun deleteGoal(item: GoalItem)

  // Projects & Project Tasks
  @Query("SELECT * FROM projects WHERE spaceId = :spaceId ORDER BY createdAt DESC")
  fun observeProjects(spaceId: String): Flow<List<ProjectItem>>

  @Query("SELECT * FROM projects WHERE spaceId = :spaceId")
  suspend fun getProjectsOnce(spaceId: String): List<ProjectItem>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProject(item: ProjectItem): Long

  @Delete suspend fun deleteProject(item: ProjectItem)

  @Query("SELECT * FROM project_tasks WHERE spaceId = :spaceId ORDER BY isDone ASC, id ASC")
  fun observeProjectTasks(spaceId: String): Flow<List<ProjectTask>>

  @Query("SELECT * FROM project_tasks WHERE spaceId = :spaceId")
  suspend fun getProjectTasksOnce(spaceId: String): List<ProjectTask>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProjectTask(task: ProjectTask): Long

  @Delete suspend fun deleteProjectTask(task: ProjectTask)

  @Query("DELETE FROM project_tasks WHERE projectId = :projectId")
  suspend fun deleteTasksForProject(projectId: Long)

  // Finance
  @Query("SELECT * FROM finance_entries WHERE spaceId = :spaceId ORDER BY dateIso DESC, id DESC")
  fun observeFinanceEntries(spaceId: String): Flow<List<FinanceEntry>>

  @Query("SELECT * FROM finance_entries WHERE spaceId = :spaceId")
  suspend fun getFinanceEntriesOnce(spaceId: String): List<FinanceEntry>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertFinanceEntry(entry: FinanceEntry): Long

  @Delete suspend fun deleteFinanceEntry(entry: FinanceEntry)

  // Assistant Messages
  @Query("SELECT * FROM assistant_messages WHERE spaceId = :spaceId ORDER BY createdAt ASC")
  fun observeAssistantMessages(spaceId: String): Flow<List<AssistantMessage>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAssistantMessage(msg: AssistantMessage): Long

  @Query("DELETE FROM assistant_messages WHERE spaceId = :spaceId")
  suspend fun clearAssistantMessages(spaceId: String)

  // Space / All Wipe
  @Query("DELETE FROM diary_entries WHERE spaceId = :spaceId")
  suspend fun wipeDiary(spaceId: String)

  @Query("DELETE FROM voice_notes WHERE spaceId = :spaceId")
  suspend fun wipeVoiceNotes(spaceId: String)

  @Query("DELETE FROM planner_tasks WHERE spaceId = :spaceId")
  suspend fun wipeTasks(spaceId: String)

  @Query("DELETE FROM reminders WHERE spaceId = :spaceId")
  suspend fun wipeReminders(spaceId: String)

  @Query("DELETE FROM timetable_slots WHERE spaceId = :spaceId")
  suspend fun wipeTimetable(spaceId: String)

  @Query("DELETE FROM content_items WHERE spaceId = :spaceId")
  suspend fun wipeContent(spaceId: String)

  @Query("DELETE FROM study_items WHERE spaceId = :spaceId")
  suspend fun wipeStudy(spaceId: String)

  @Query("DELETE FROM habits WHERE spaceId = :spaceId")
  suspend fun wipeHabits(spaceId: String)

  @Query("DELETE FROM goals WHERE spaceId = :spaceId")
  suspend fun wipeGoals(spaceId: String)

  @Query("DELETE FROM projects WHERE spaceId = :spaceId")
  suspend fun wipeProjects(spaceId: String)

  @Query("DELETE FROM project_tasks WHERE spaceId = :spaceId")
  suspend fun wipeProjectTasks(spaceId: String)

  @Query("DELETE FROM finance_entries WHERE spaceId = :spaceId")
  suspend fun wipeFinance(spaceId: String)

  @Query("DELETE FROM diary_entries") suspend fun deleteAllDiary()
  @Query("DELETE FROM voice_notes") suspend fun deleteAllVoiceNotes()
  @Query("DELETE FROM planner_tasks") suspend fun deleteAllTasks()
  @Query("DELETE FROM reminders") suspend fun deleteAllReminders()
  @Query("DELETE FROM timetable_slots") suspend fun deleteAllTimetable()
  @Query("DELETE FROM content_items") suspend fun deleteAllContent()
  @Query("DELETE FROM study_items") suspend fun deleteAllStudy()
  @Query("DELETE FROM habits") suspend fun deleteAllHabits()
  @Query("DELETE FROM goals") suspend fun deleteAllGoals()
  @Query("DELETE FROM projects") suspend fun deleteAllProjects()
  @Query("DELETE FROM project_tasks") suspend fun deleteAllProjectTasks()
  @Query("DELETE FROM finance_entries") suspend fun deleteAllFinance()
  @Query("DELETE FROM assistant_messages") suspend fun deleteAllAssistantMessages()
}
