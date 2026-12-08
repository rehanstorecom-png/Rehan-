package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.assistant.LocalRuleBasedAssistant
import com.example.audio.RecordingStatus
import com.example.audio.VoiceRecorderManager
import com.example.data.local.*
import com.example.data.repository.InnerSpaceRepository
import com.example.reminders.ReminderScheduler
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class MainNavDestination(val route: String) {
  COMMAND("command"),
  PLAN("plan"),
  STUDIO("studio"),
  LIFE("life"),
  ASSISTANT("assistant"),
}

enum class PlanSubTab(val label: String) {
  TASKS("Daily Planner"),
  TIMETABLE("Timetable"),
  REMINDERS("Reminders"),
  PROJECTS("Projects"),
}

enum class StudioSubTab(val label: String) {
  CREATOR("Content Creator"),
  STUDY("Study Manager"),
}

enum class LifeSubTab(val label: String) {
  DIARY("Diary"),
  VOICE("Voice Notes"),
  HABITS("Habits & Wellness"),
  GOALS("Dreams & Goals"),
  FINANCE("Finance"),
}

data class SpaceDataBundle(
  val diary: List<DiaryEntry> = emptyList(),
  val voiceNotes: List<VoiceNote> = emptyList(),
  val tasks: List<PlannerTask> = emptyList(),
  val reminders: List<ReminderItem> = emptyList(),
  val timetable: List<TimetableSlot> = emptyList(),
  val contentItems: List<ContentItem> = emptyList(),
  val studyItems: List<StudyItem> = emptyList(),
  val habits: List<HabitItem> = emptyList(),
  val goals: List<GoalItem> = emptyList(),
  val projects: List<ProjectItem> = emptyList(),
  val projectTasks: List<ProjectTask> = emptyList(),
  val financeEntries: List<FinanceEntry> = emptyList(),
  val assistantMessages: List<AssistantMessage> = emptyList(),
)

data class InnerSpaceUiState(
  val prefs: UserPreferences = UserPreferences(),
  val data: SpaceDataBundle = SpaceDataBundle(),
  val selectedNav: MainNavDestination = MainNavDestination.COMMAND,
  val planTab: PlanSubTab = PlanSubTab.TASKS,
  val studioTab: StudioSubTab = StudioSubTab.CREATOR,
  val lifeTab: LifeSubTab = LifeSubTab.DIARY,
  val showSettingsSheet: Boolean = false,
  val recordingStatus: RecordingStatus = RecordingStatus.IDLE,
  val recordingSeconds: Int = 0,
  val playingVoiceId: Long? = null,
  val playbackProgressFraction: Float = 0f,
  val isSpeechSupported: Boolean = false,
  val studyTimerFocusMinutes: Int = 25,
  val studyTimerSecondsLeft: Int = 25 * 60,
  val studyTimerRunning: Boolean = false,
  val statusMessage: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class InnerSpaceViewModel(application: Application) : AndroidViewModel(application) {
  private val db = InnerSpaceDatabase.getInstance(application)
  private val prefsManager = PreferencesManager(application)
  val repository = InnerSpaceRepository(db.dao(), prefsManager)
  private val voiceManager = VoiceRecorderManager(application)
  private val assistantEngine =
    LocalRuleBasedAssistant(repository) { reminder ->
      ReminderScheduler.scheduleReminder(getApplication(), reminder)
    }

  private val navState = MutableStateFlow(MainNavDestination.COMMAND)
  private val planTabState = MutableStateFlow(PlanSubTab.TASKS)
  private val studioTabState = MutableStateFlow(StudioSubTab.CREATOR)
  private val lifeTabState = MutableStateFlow(LifeSubTab.DIARY)
  private val settingsSheetState = MutableStateFlow(false)
  private val recordingStatusState = MutableStateFlow(RecordingStatus.IDLE)
  private val recordingSecondsState = MutableStateFlow(0)
  private val playingVoiceIdState = MutableStateFlow<Long?>(null)
  private val playbackProgressState = MutableStateFlow(0f)
  private val studyFocusMinsState = MutableStateFlow(25)
  private val studySecondsLeftState = MutableStateFlow(25 * 60)
  private val studyRunningState = MutableStateFlow(false)
  private val statusMessageState = MutableStateFlow<String?>(null)

  private var recordingTimerJob: Job? = null
  private var playbackTimerJob: Job? = null
  private var studyTimerJob: Job? = null

  private val spaceBundleFlow: Flow<SpaceDataBundle> =
    prefsManager.preferencesFlow
      .map { it.activeSpaceId }
      .distinctUntilChanged()
      .flatMapLatest { spaceId ->
        val flowA =
          combine(
            repository.observeDiary(spaceId),
            repository.observeVoiceNotes(spaceId),
            repository.observeTasks(spaceId),
            repository.observeReminders(spaceId),
            repository.observeTimetable(spaceId),
          ) { d, v, t, r, tt -> DataPartA(d, v, t, r, tt) }
        val flowB =
          combine(
            repository.observeContentItems(spaceId),
            repository.observeStudyItems(spaceId),
            repository.observeHabits(spaceId),
            repository.observeGoals(spaceId),
            repository.observeProjects(spaceId),
          ) { c, s, h, g, p -> DataPartB(c, s, h, g, p) }
        val flowC =
          combine(
            repository.observeProjectTasks(spaceId),
            repository.observeFinanceEntries(spaceId),
            repository.observeAssistantMessages(spaceId),
          ) { pt, f, am -> Triple(pt, f, am) }

        combine(flowA, flowB, flowC) { a, b, c ->
          SpaceDataBundle(
            diary = a.diary,
            voiceNotes = a.voice,
            tasks = a.tasks,
            reminders = a.reminders,
            timetable = a.timetable,
            contentItems = b.content,
            studyItems = b.study,
            habits = b.habits,
            goals = b.goals,
            projects = b.projects,
            projectTasks = c.first,
            financeEntries = c.second,
            assistantMessages = c.third,
          )
        }
      }

  private val navBundleFlow =
    combine(navState, planTabState, studioTabState, lifeTabState, settingsSheetState) {
      nav, plan, studio, life, settings ->
      NavStateBundle(nav, plan, studio, life, settings)
    }

  private val mediaStudyFlow =
    combine(
      recordingStatusState,
      recordingSecondsState,
      playingVoiceIdState,
      playbackProgressState,
      studyFocusMinsState,
    ) { recStatus, recSec, playId, playProg, studyMins ->
      MediaStateBundle(recStatus, recSec, playId, playProg, studyMins)
    }

  val uiState: StateFlow<InnerSpaceUiState> =
    combine(
      prefsManager.preferencesFlow,
      spaceBundleFlow,
      navBundleFlow,
      mediaStudyFlow,
      combine(studySecondsLeftState, studyRunningState, statusMessageState) { sec, run, msg ->
        Triple(sec, run, msg)
      },
    ) { prefs, data, nav, media, studyMisc ->
      InnerSpaceUiState(
        prefs = prefs,
        data = data,
        selectedNav = nav.nav,
        planTab = nav.plan,
        studioTab = nav.studio,
        lifeTab = nav.life,
        showSettingsSheet = nav.settings,
        recordingStatus = media.recStatus,
        recordingSeconds = media.recSec,
        playingVoiceId = media.playId,
        playbackProgressFraction = media.playProg,
        isSpeechSupported = voiceManager.isSpeechRecognitionSupported(),
        studyTimerFocusMinutes = media.studyMins,
        studyTimerSecondsLeft = studyMisc.first,
        studyTimerRunning = studyMisc.second,
        statusMessage = studyMisc.third,
      )
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = InnerSpaceUiState(isSpeechSupported = voiceManager.isSpeechRecognitionSupported()),
    )

  fun todayIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

  fun clearStatusMessage() {
    statusMessageState.value = null
  }

  fun showMessage(msg: String) {
    statusMessageState.value = msg
  }

  // Navigation
  fun selectNav(dest: MainNavDestination) {
    navState.value = dest
  }

  fun openPlanTab(tab: PlanSubTab) {
    planTabState.value = tab
    navState.value = MainNavDestination.PLAN
  }

  fun openStudioTab(tab: StudioSubTab) {
    studioTabState.value = tab
    navState.value = MainNavDestination.STUDIO
  }

  fun openLifeTab(tab: LifeSubTab) {
    lifeTabState.value = tab
    navState.value = MainNavDestination.LIFE
  }

  fun setSettingsOpen(open: Boolean) {
    settingsSheetState.value = open
  }

  // Diary
  fun saveDiaryDraft(title: String, content: String, category: String) {
    viewModelScope.launch { prefsManager.saveDiaryDraft(title, content, category) }
  }

  fun saveDiaryEntry(entry: DiaryEntry, clearDraft: Boolean = true) {
    viewModelScope.launch {
      val spaceId = uiState.value.prefs.activeSpaceId
      repository.upsertDiary(entry.copy(spaceId = spaceId, updatedAt = System.currentTimeMillis()))
      if (clearDraft) prefsManager.saveDiaryDraft("", "", "Reflection")
    }
  }

  fun toggleDiaryFavorite(entry: DiaryEntry) {
    viewModelScope.launch { repository.upsertDiary(entry.copy(isFavorite = !entry.isFavorite)) }
  }

  fun deleteDiaryEntry(entry: DiaryEntry) {
    viewModelScope.launch { repository.deleteDiary(entry) }
  }

  // Voice Notes
  fun startRecording() {
    val result = voiceManager.startRecording()
    if (result.isSuccess) {
      recordingStatusState.value = RecordingStatus.RECORDING
      recordingSecondsState.value = 0
      startRecTimer()
    } else {
      statusMessageState.value = "Could not start microphone recording."
    }
  }

  fun pauseRecording() {
    if (voiceManager.pauseRecording()) {
      recordingStatusState.value = RecordingStatus.PAUSED
      recordingTimerJob?.cancel()
    }
  }

  fun resumeRecording() {
    if (voiceManager.resumeRecording()) {
      recordingStatusState.value = RecordingStatus.RECORDING
      startRecTimer()
    }
  }

  fun stopAndSaveRecording(customTitle: String = "", transcript: String = "") {
    recordingTimerJob?.cancel()
    val wasPaused = recordingStatusState.value == RecordingStatus.PAUSED
    val stopped = voiceManager.stopRecording(wasPaused)
    recordingStatusState.value = RecordingStatus.IDLE
    recordingSecondsState.value = 0
    if (stopped != null) {
      val (file, durationMs) = stopped
      val title =
        customTitle.ifBlank {
          "Voice Note ${SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date())}"
        }
      viewModelScope.launch {
        repository.upsertVoiceNote(
          VoiceNote(
            spaceId = uiState.value.prefs.activeSpaceId,
            title = title,
            filePath = file.absolutePath,
            durationMs = durationMs,
            transcript = transcript,
          )
        )
        statusMessageState.value = "Voice note saved locally."
      }
    }
  }

  private fun startRecTimer() {
    recordingTimerJob?.cancel()
    recordingTimerJob = viewModelScope.launch {
      while (recordingStatusState.value == RecordingStatus.RECORDING) {
        delay(1000L)
        recordingSecondsState.value += 1
      }
    }
  }

  fun togglePlayVoiceNote(note: VoiceNote) {
    if (playingVoiceIdState.value == note.id) {
      voiceManager.stopPlayback()
      playbackTimerJob?.cancel()
      playingVoiceIdState.value = null
      playbackProgressState.value = 0f
      return
    }
    val res =
      voiceManager.playFile(note.filePath) {
        playbackTimerJob?.cancel()
        playingVoiceIdState.value = null
        playbackProgressState.value = 0f
      }
    if (res.isSuccess) {
      playingVoiceIdState.value = note.id
      playbackTimerJob?.cancel()
      playbackTimerJob = viewModelScope.launch {
        while (voiceManager.isPlaying()) {
          val dur = voiceManager.durationMs().coerceAtLeast(1)
          playbackProgressState.value = (voiceManager.currentPositionMs().toFloat() / dur).coerceIn(0f, 1f)
          delay(150L)
        }
      }
    } else {
      statusMessageState.value = "Unable to play audio file."
    }
  }

  fun renameVoiceNote(note: VoiceNote, newTitle: String) {
    if (newTitle.isBlank()) return
    viewModelScope.launch { repository.upsertVoiceNote(note.copy(title = newTitle.trim())) }
  }

  fun updateVoiceTranscript(note: VoiceNote, transcript: String) {
    viewModelScope.launch { repository.upsertVoiceNote(note.copy(transcript = transcript)) }
  }

  fun deleteVoiceNote(note: VoiceNote) {
    if (playingVoiceIdState.value == note.id) {
      voiceManager.stopPlayback()
      playingVoiceIdState.value = null
    }
    voiceManager.deleteAudioFile(note.filePath)
    viewModelScope.launch { repository.deleteVoiceNote(note) }
  }

  // Tasks
  fun saveTask(task: PlannerTask) {
    viewModelScope.launch {
      repository.upsertTask(task.copy(spaceId = uiState.value.prefs.activeSpaceId))
    }
  }

  fun toggleTaskComplete(task: PlannerTask) {
    viewModelScope.launch {
      repository.upsertTask(task.copy(isCompleted = !task.isCompleted))
    }
  }

  fun rescheduleTaskTomorrow(task: PlannerTask) {
    val tomorrowMillis = System.currentTimeMillis() + 24L * 60 * 60 * 1000
    val tomorrowIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(tomorrowMillis))
    viewModelScope.launch {
      repository.upsertTask(task.copy(dateIso = tomorrowIso, isCompleted = false))
      statusMessageState.value = "Rescheduled to $tomorrowIso"
    }
  }

  fun deleteTask(task: PlannerTask) {
    viewModelScope.launch { repository.deleteTask(task) }
  }

  // Reminders
  fun saveReminder(item: ReminderItem) {
    viewModelScope.launch {
      val withSpace = item.copy(spaceId = uiState.value.prefs.activeSpaceId)
      val id = repository.upsertReminder(withSpace)
      ReminderScheduler.scheduleReminder(getApplication(), withSpace.copy(id = id))
    }
  }

  fun toggleReminderEnabled(item: ReminderItem) {
    viewModelScope.launch {
      val updated = item.copy(isEnabled = !item.isEnabled, isSnoozed = false)
      repository.upsertReminder(updated)
      ReminderScheduler.scheduleReminder(getApplication(), updated)
    }
  }

  fun snoozeReminder(item: ReminderItem, minutes: Int = 10) {
    viewModelScope.launch {
      val updated =
        item.copy(
          triggerAtMillis = System.currentTimeMillis() + minutes * 60_000L,
          isSnoozed = true,
          isEnabled = true,
        )
      repository.upsertReminder(updated)
      ReminderScheduler.scheduleReminder(getApplication(), updated)
      statusMessageState.value = "Snoozed for $minutes minutes."
    }
  }

  fun dismissReminder(item: ReminderItem) {
    viewModelScope.launch {
      val updated = item.copy(isEnabled = false, isSnoozed = false)
      repository.upsertReminder(updated)
      ReminderScheduler.cancelReminder(getApplication(), item.id)
    }
  }

  fun deleteReminder(item: ReminderItem) {
    viewModelScope.launch {
      ReminderScheduler.cancelReminder(getApplication(), item.id)
      repository.deleteReminder(item)
    }
  }

  // Timetable
  fun saveTimetableSlot(slot: TimetableSlot) {
    viewModelScope.launch {
      repository.upsertTimetableSlot(slot.copy(spaceId = uiState.value.prefs.activeSpaceId))
    }
  }

  fun deleteTimetableSlot(slot: TimetableSlot) {
    viewModelScope.launch { repository.deleteTimetableSlot(slot) }
  }

  // Content Creator
  fun saveContentItem(item: ContentItem) {
    viewModelScope.launch {
      repository.upsertContentItem(item.copy(spaceId = uiState.value.prefs.activeSpaceId))
    }
  }

  fun advanceContentStage(item: ContentItem) {
    val stages = listOf("IDEA", "SCRIPTING", "SHOOTING", "EDITING", "DESIGN", "SCHEDULED", "PUBLISHED")
    val nextIdx = (stages.indexOf(item.stage) + 1).coerceAtMost(stages.lastIndex)
    viewModelScope.launch { repository.upsertContentItem(item.copy(stage = stages[nextIdx])) }
  }

  fun deleteContentItem(item: ContentItem) {
    viewModelScope.launch { repository.deleteContentItem(item) }
  }

  // Study Manager & Timer
  fun saveStudyItem(item: StudyItem) {
    viewModelScope.launch {
      repository.upsertStudyItem(item.copy(spaceId = uiState.value.prefs.activeSpaceId))
    }
  }

  fun deleteStudyItem(item: StudyItem) {
    viewModelScope.launch { repository.deleteStudyItem(item) }
  }

  fun setStudyTimerMinutes(minutes: Int) {
    studyTimerJob?.cancel()
    studyRunningState.value = false
    studyFocusMinsState.value = minutes
    studySecondsLeftState.value = minutes * 60
  }

  fun toggleStudyTimer() {
    if (studyRunningState.value) {
      studyRunningState.value = false
      studyTimerJob?.cancel()
    } else {
      studyRunningState.value = true
      studyTimerJob?.cancel()
      studyTimerJob = viewModelScope.launch {
        while (studyRunningState.value && studySecondsLeftState.value > 0) {
          delay(1000L)
          studySecondsLeftState.value -= 1
        }
        if (studySecondsLeftState.value == 0) {
          studyRunningState.value = false
          statusMessageState.value = "Study focus session complete! Take a short break."
        }
      }
    }
  }

  fun resetStudyTimer() {
    studyTimerJob?.cancel()
    studyRunningState.value = false
    studySecondsLeftState.value = studyFocusMinsState.value * 60
  }

  // Habits & Wellness
  fun saveHabit(habit: HabitItem) {
    viewModelScope.launch {
      repository.upsertHabit(habit.copy(spaceId = uiState.value.prefs.activeSpaceId))
    }
  }

  fun checkInHabitToday(habit: HabitItem) {
    val today = todayIso()
    if (habit.lastCheckedDateIso == today) return
    viewModelScope.launch {
      repository.upsertHabit(
        habit.copy(
          streakCount = habit.streakCount + 1,
          totalCheckIns = habit.totalCheckIns + 1,
          lastCheckedDateIso = today,
        )
      )
    }
  }

  fun deleteHabit(habit: HabitItem) {
    viewModelScope.launch { repository.deleteHabit(habit) }
  }

  fun updateWaterCount(delta: Int) {
    val prefs = uiState.value.prefs
    val today = todayIso()
    val currentCount = if (prefs.waterDateIso == today) prefs.waterTodayCount else 0
    viewModelScope.launch {
      prefsManager.updateWaterIntake((currentCount + delta).coerceAtLeast(0), prefs.waterGoalGlasses, today)
    }
  }

  fun updateWaterGoal(goal: Int) {
    val prefs = uiState.value.prefs
    val today = todayIso()
    val currentCount = if (prefs.waterDateIso == today) prefs.waterTodayCount else 0
    viewModelScope.launch { prefsManager.updateWaterIntake(currentCount, goal, today) }
  }

  fun updateSleepSchedule(bedtime: String, wakeTime: String) {
    viewModelScope.launch { prefsManager.updateSleepSchedule(bedtime, wakeTime) }
  }

  // Goals
  fun saveGoal(goal: GoalItem) {
    viewModelScope.launch {
      repository.upsertGoal(goal.copy(spaceId = uiState.value.prefs.activeSpaceId))
    }
  }

  fun deleteGoal(goal: GoalItem) {
    viewModelScope.launch { repository.deleteGoal(goal) }
  }

  // Projects
  fun saveProject(project: ProjectItem) {
    viewModelScope.launch {
      repository.upsertProject(project.copy(spaceId = uiState.value.prefs.activeSpaceId))
    }
  }

  fun deleteProject(project: ProjectItem) {
    viewModelScope.launch { repository.deleteProject(project) }
  }

  fun saveProjectTask(task: ProjectTask) {
    viewModelScope.launch {
      repository.upsertProjectTask(task.copy(spaceId = uiState.value.prefs.activeSpaceId))
    }
  }

  fun toggleProjectTask(task: ProjectTask) {
    viewModelScope.launch { repository.upsertProjectTask(task.copy(isDone = !task.isDone)) }
  }

  fun deleteProjectTask(task: ProjectTask) {
    viewModelScope.launch { repository.deleteProjectTask(task) }
  }

  // Finance
  fun saveFinanceEntry(entry: FinanceEntry) {
    viewModelScope.launch {
      repository.upsertFinanceEntry(entry.copy(spaceId = uiState.value.prefs.activeSpaceId))
    }
  }

  fun deleteFinanceEntry(entry: FinanceEntry) {
    viewModelScope.launch { repository.deleteFinanceEntry(entry) }
  }

  fun updateMonthlyBudget(amount: Double, currency: String) {
    viewModelScope.launch { prefsManager.setMonthlyBudget(amount, currency) }
  }

  // Assistant
  fun sendAssistantQuery(query: String) {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return
    val spaceId = uiState.value.prefs.activeSpaceId
    val language = uiState.value.prefs.language
    viewModelScope.launch {
      repository.insertAssistantMessage(
        AssistantMessage(spaceId = spaceId, isUser = true, text = trimmed, languageTag = language.name)
      )
      val response = assistantEngine.handleQuery(trimmed, language, spaceId)
      repository.insertAssistantMessage(
        AssistantMessage(spaceId = spaceId, isUser = false, text = response.reply, languageTag = language.name)
      )
    }
  }

  fun clearAssistantChat() {
    viewModelScope.launch { repository.clearAssistantMessages(uiState.value.prefs.activeSpaceId) }
  }

  // Personalization & Spaces & Backup
  fun switchSpace(spaceId: String) = viewModelScope.launch { prefsManager.setActiveSpace(spaceId) }
  fun createSpace(name: String) = viewModelScope.launch { prefsManager.addSpace(name) }
  fun setThemePreset(preset: AppThemePreset) = viewModelScope.launch { prefsManager.setThemePreset(preset) }
  fun setAccentChoice(accent: AccentChoice) = viewModelScope.launch { prefsManager.setAccentChoice(accent) }
  fun setFontSize(choice: FontSizeChoice) = viewModelScope.launch { prefsManager.setFontSize(choice) }
  fun setLanguage(lang: AppLanguage) = viewModelScope.launch { prefsManager.setLanguage(lang) }
  fun addCustomCategory(cat: String) = viewModelScope.launch { prefsManager.addCustomCategory(cat) }
  fun addCustomRoutine(routine: String) = viewModelScope.launch { prefsManager.addCustomRoutine(routine) }
  fun toggleDashboardWidget(key: String) = viewModelScope.launch { prefsManager.toggleDashboardWidget(key) }

  suspend fun buildExportJson(): String = repository.exportSpaceJson(uiState.value.prefs.activeSpaceId)

  fun importBackupJson(json: String) {
    viewModelScope.launch {
      val count =
        runCatching { repository.importJson(json, uiState.value.prefs.activeSpaceId) }
          .getOrElse {
            statusMessageState.value = "Invalid backup JSON format."
            return@launch
          }
      statusMessageState.value = "Imported $count items into '${uiState.value.prefs.activeSpaceId}'."
    }
  }

  fun deleteCurrentSpaceData() {
    viewModelScope.launch {
      repository.deleteSpaceData(uiState.value.prefs.activeSpaceId)
      statusMessageState.value = "Cleared current space data."
    }
  }

  fun deleteAllPersonalData() {
    viewModelScope.launch {
      repository.deleteAllPersonalData()
      statusMessageState.value = "All local personal data deleted."
    }
  }

  override fun onCleared() {
    super.onCleared()
    voiceManager.releaseAll()
  }
}

private data class DataPartA(
  val diary: List<DiaryEntry>,
  val voice: List<VoiceNote>,
  val tasks: List<PlannerTask>,
  val reminders: List<ReminderItem>,
  val timetable: List<TimetableSlot>,
)

private data class DataPartB(
  val content: List<ContentItem>,
  val study: List<StudyItem>,
  val habits: List<HabitItem>,
  val goals: List<GoalItem>,
  val projects: List<ProjectItem>,
)

private data class NavStateBundle(
  val nav: MainNavDestination,
  val plan: PlanSubTab,
  val studio: StudioSubTab,
  val life: LifeSubTab,
  val settings: Boolean,
)

private data class MediaStateBundle(
  val recStatus: RecordingStatus,
  val recSec: Int,
  val playId: Long?,
  val playProg: Float,
  val studyMins: Int,
)
