package com.example.data.repository

import com.example.data.backup.JsonBackupManager
import com.example.data.local.*
import kotlinx.coroutines.flow.Flow

class InnerSpaceRepository(
  private val dao: InnerSpaceDao,
  val prefs: PreferencesManager,
) {
  fun observeDiary(spaceId: String): Flow<List<DiaryEntry>> = dao.observeDiary(spaceId)
  suspend fun upsertDiary(entry: DiaryEntry): Long = dao.upsertDiary(entry)
  suspend fun deleteDiary(entry: DiaryEntry) = dao.deleteDiary(entry)
  suspend fun getDiaryOnce(spaceId: String): List<DiaryEntry> = dao.getDiaryOnce(spaceId)

  fun observeVoiceNotes(spaceId: String): Flow<List<VoiceNote>> = dao.observeVoiceNotes(spaceId)
  suspend fun upsertVoiceNote(note: VoiceNote): Long = dao.upsertVoiceNote(note)
  suspend fun deleteVoiceNote(note: VoiceNote) = dao.deleteVoiceNote(note)

  fun observeTasks(spaceId: String): Flow<List<PlannerTask>> = dao.observeTasks(spaceId)
  suspend fun upsertTask(task: PlannerTask): Long = dao.upsertTask(task)
  suspend fun deleteTask(task: PlannerTask) = dao.deleteTask(task)
  suspend fun getTasksOnce(spaceId: String): List<PlannerTask> = dao.getTasksOnce(spaceId)

  fun observeReminders(spaceId: String): Flow<List<ReminderItem>> = dao.observeReminders(spaceId)
  suspend fun upsertReminder(item: ReminderItem): Long = dao.upsertReminder(item)
  suspend fun deleteReminder(item: ReminderItem) = dao.deleteReminder(item)
  suspend fun getRemindersOnce(spaceId: String): List<ReminderItem> = dao.getRemindersOnce(spaceId)

  fun observeTimetable(spaceId: String): Flow<List<TimetableSlot>> = dao.observeTimetable(spaceId)
  suspend fun upsertTimetableSlot(slot: TimetableSlot): Long = dao.upsertTimetableSlot(slot)
  suspend fun deleteTimetableSlot(slot: TimetableSlot) = dao.deleteTimetableSlot(slot)
  suspend fun getTimetableOnce(spaceId: String): List<TimetableSlot> = dao.getTimetableOnce(spaceId)

  fun observeContentItems(spaceId: String): Flow<List<ContentItem>> = dao.observeContentItems(spaceId)
  suspend fun upsertContentItem(item: ContentItem): Long = dao.upsertContentItem(item)
  suspend fun deleteContentItem(item: ContentItem) = dao.deleteContentItem(item)

  fun observeStudyItems(spaceId: String): Flow<List<StudyItem>> = dao.observeStudyItems(spaceId)
  suspend fun upsertStudyItem(item: StudyItem): Long = dao.upsertStudyItem(item)
  suspend fun deleteStudyItem(item: StudyItem) = dao.deleteStudyItem(item)

  fun observeHabits(spaceId: String): Flow<List<HabitItem>> = dao.observeHabits(spaceId)
  suspend fun upsertHabit(item: HabitItem): Long = dao.upsertHabit(item)
  suspend fun deleteHabit(item: HabitItem) = dao.deleteHabit(item)

  fun observeGoals(spaceId: String): Flow<List<GoalItem>> = dao.observeGoals(spaceId)
  suspend fun upsertGoal(item: GoalItem): Long = dao.upsertGoal(item)
  suspend fun deleteGoal(item: GoalItem) = dao.deleteGoal(item)
  suspend fun getGoalsOnce(spaceId: String): List<GoalItem> = dao.getGoalsOnce(spaceId)

  fun observeProjects(spaceId: String): Flow<List<ProjectItem>> = dao.observeProjects(spaceId)
  suspend fun upsertProject(item: ProjectItem): Long = dao.upsertProject(item)
  suspend fun deleteProject(item: ProjectItem) {
    dao.deleteTasksForProject(item.id)
    dao.deleteProject(item)
  }

  fun observeProjectTasks(spaceId: String): Flow<List<ProjectTask>> = dao.observeProjectTasks(spaceId)
  suspend fun upsertProjectTask(task: ProjectTask): Long = dao.upsertProjectTask(task)
  suspend fun deleteProjectTask(task: ProjectTask) = dao.deleteProjectTask(task)

  fun observeFinanceEntries(spaceId: String): Flow<List<FinanceEntry>> = dao.observeFinanceEntries(spaceId)
  suspend fun upsertFinanceEntry(entry: FinanceEntry): Long = dao.upsertFinanceEntry(entry)
  suspend fun deleteFinanceEntry(entry: FinanceEntry) = dao.deleteFinanceEntry(entry)

  fun observeAssistantMessages(spaceId: String): Flow<List<AssistantMessage>> =
    dao.observeAssistantMessages(spaceId)
  suspend fun insertAssistantMessage(msg: AssistantMessage): Long = dao.insertAssistantMessage(msg)
  suspend fun clearAssistantMessages(spaceId: String) = dao.clearAssistantMessages(spaceId)

  suspend fun exportSpaceJson(spaceId: String): String =
    JsonBackupManager.exportSpaceToJson(dao, spaceId)

  suspend fun importJson(jsonString: String, targetSpaceId: String): Int =
    JsonBackupManager.importJsonIntoSpace(dao, jsonString, targetSpaceId)

  suspend fun deleteSpaceData(spaceId: String) {
    dao.wipeDiary(spaceId)
    dao.wipeVoiceNotes(spaceId)
    dao.wipeTasks(spaceId)
    dao.wipeReminders(spaceId)
    dao.wipeTimetable(spaceId)
    dao.wipeContent(spaceId)
    dao.wipeStudy(spaceId)
    dao.wipeHabits(spaceId)
    dao.wipeGoals(spaceId)
    dao.wipeProjects(spaceId)
    dao.wipeProjectTasks(spaceId)
    dao.wipeFinance(spaceId)
    dao.clearAssistantMessages(spaceId)
  }

  suspend fun deleteAllPersonalData() {
    dao.deleteAllDiary()
    dao.deleteAllVoiceNotes()
    dao.deleteAllTasks()
    dao.deleteAllReminders()
    dao.deleteAllTimetable()
    dao.deleteAllContent()
    dao.deleteAllStudy()
    dao.deleteAllHabits()
    dao.deleteAllGoals()
    dao.deleteAllProjects()
    dao.deleteAllProjectTasks()
    dao.deleteAllFinance()
    dao.deleteAllAssistantMessages()
    prefs.resetAllPreferences()
  }
}
