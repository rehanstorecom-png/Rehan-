package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "inner_space_prefs")

enum class AppThemePreset(val label: String, val isDark: Boolean) {
  NAVY_DARK("Midnight Navy", true),
  LIGHT("Morning Pearl", false),
  FOREST_DARK("Deep Emerald", true),
  SLATE_INDIGO("Obsidian Indigo", true),
}

enum class AccentChoice(val label: String) {
  CYAN("Luminous Cyan"),
  EMERALD("Mint Emerald"),
  AMBER("Warm Gold"),
  CORAL("Soft Coral"),
  VIOLET("Astral Violet"),
}

enum class FontSizeChoice(val label: String, val multiplier: Float) {
  COMPACT("Compact", 0.92f),
  STANDARD("Standard", 1.0f),
  LARGE("Large", 1.12f),
}

enum class AppLanguage(val label: String, val nativeLabel: String) {
  ENGLISH("English", "English"),
  URDU("Urdu", "اردو"),
  HINDI("Hindi", "हिन्दी"),
  ROMAN_URDU("Roman Urdu", "Roman Urdu"),
}

data class UserPreferences(
  val activeSpaceId: String = "personal",
  val availableSpaces: List<String> = listOf("personal", "work", "study"),
  val themePreset: AppThemePreset = AppThemePreset.NAVY_DARK,
  val accentChoice: AccentChoice = AccentChoice.CYAN,
  val fontSize: FontSizeChoice = FontSizeChoice.STANDARD,
  val language: AppLanguage = AppLanguage.ENGLISH,
  val customCategories: List<String> = listOf("Reflection", "Gratitude", "Ideas", "Dreams", "Lessons"),
  val customRoutines: List<String> = listOf("Morning Sunlight", "Deep Focus Block", "Evening Review"),
  val enabledDashboardWidgets: Set<String> =
    setOf("TIMETABLE", "REMINDER", "TASKS", "GOALS", "PROJECTS", "DIARY", "CREATOR", "QUICK_ACTIONS"),
  val monthlyBudget: Double = 1500.0,
  val currencySymbol: String = "$",
  val diaryDraftTitle: String = "",
  val diaryDraftContent: String = "",
  val diaryDraftCategory: String = "Reflection",
  val waterGoalGlasses: Int = 8,
  val waterTodayCount: Int = 0,
  val waterDateIso: String = "",
  val sleepBedtime: String = "10:30 PM",
  val sleepWakeTime: String = "06:30 AM",
)

class PreferencesManager(private val context: Context) {
  private object Keys {
    val ACTIVE_SPACE = stringPreferencesKey("active_space_id")
    val AVAILABLE_SPACES = stringPreferencesKey("available_spaces_csv")
    val THEME_PRESET = stringPreferencesKey("theme_preset")
    val ACCENT_CHOICE = stringPreferencesKey("accent_choice")
    val FONT_SIZE = stringPreferencesKey("font_size")
    val LANGUAGE = stringPreferencesKey("language")
    val CUSTOM_CATEGORIES = stringPreferencesKey("custom_categories")
    val CUSTOM_ROUTINES = stringPreferencesKey("custom_routines")
    val DASHBOARD_WIDGETS = stringPreferencesKey("dashboard_widgets")
    val MONTHLY_BUDGET = doublePreferencesKey("monthly_budget")
    val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
    val DRAFT_TITLE = stringPreferencesKey("diary_draft_title")
    val DRAFT_CONTENT = stringPreferencesKey("diary_draft_content")
    val DRAFT_CATEGORY = stringPreferencesKey("diary_draft_category")
    val WATER_GOAL = intPreferencesKey("water_goal_glasses")
    val WATER_COUNT = intPreferencesKey("water_today_count")
    val WATER_DATE = stringPreferencesKey("water_date_iso")
    val SLEEP_BEDTIME = stringPreferencesKey("sleep_bedtime")
    val SLEEP_WAKETIME = stringPreferencesKey("sleep_waketime")
  }

  val preferencesFlow: Flow<UserPreferences> =
    context.dataStore.data.map { prefs ->
      val spacesRaw = prefs[Keys.AVAILABLE_SPACES] ?: "personal,work,study"
      val categoriesRaw = prefs[Keys.CUSTOM_CATEGORIES] ?: "Reflection,Gratitude,Ideas,Dreams,Lessons"
      val routinesRaw = prefs[Keys.CUSTOM_ROUTINES] ?: "Morning Sunlight,Deep Focus Block,Evening Review"
      val widgetsRaw =
        prefs[Keys.DASHBOARD_WIDGETS]
          ?: "TIMETABLE,REMINDER,TASKS,GOALS,PROJECTS,DIARY,CREATOR,QUICK_ACTIONS"
      UserPreferences(
        activeSpaceId = prefs[Keys.ACTIVE_SPACE] ?: "personal",
        availableSpaces = spacesRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("personal") },
        themePreset =
          runCatching { AppThemePreset.valueOf(prefs[Keys.THEME_PRESET] ?: "") }
            .getOrDefault(AppThemePreset.NAVY_DARK),
        accentChoice =
          runCatching { AccentChoice.valueOf(prefs[Keys.ACCENT_CHOICE] ?: "") }
            .getOrDefault(AccentChoice.CYAN),
        fontSize =
          runCatching { FontSizeChoice.valueOf(prefs[Keys.FONT_SIZE] ?: "") }
            .getOrDefault(FontSizeChoice.STANDARD),
        language =
          runCatching { AppLanguage.valueOf(prefs[Keys.LANGUAGE] ?: "") }
            .getOrDefault(AppLanguage.ENGLISH),
        customCategories = categoriesRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() },
        customRoutines = routinesRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() },
        enabledDashboardWidgets = widgetsRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet(),
        monthlyBudget = prefs[Keys.MONTHLY_BUDGET] ?: 1500.0,
        currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: "$",
        diaryDraftTitle = prefs[Keys.DRAFT_TITLE] ?: "",
        diaryDraftContent = prefs[Keys.DRAFT_CONTENT] ?: "",
        diaryDraftCategory = prefs[Keys.DRAFT_CATEGORY] ?: "Reflection",
        waterGoalGlasses = prefs[Keys.WATER_GOAL] ?: 8,
        waterTodayCount = prefs[Keys.WATER_COUNT] ?: 0,
        waterDateIso = prefs[Keys.WATER_DATE] ?: "",
        sleepBedtime = prefs[Keys.SLEEP_BEDTIME] ?: "10:30 PM",
        sleepWakeTime = prefs[Keys.SLEEP_WAKETIME] ?: "06:30 AM",
      )
    }

  suspend fun setActiveSpace(spaceId: String) =
    context.dataStore.edit { it[Keys.ACTIVE_SPACE] = spaceId }

  suspend fun addSpace(spaceId: String) {
    val clean = spaceId.trim().lowercase().replace(Regex("[^a-z0-9_-]"), "_")
    if (clean.isEmpty()) return
    context.dataStore.edit { prefs ->
      val current =
        (prefs[Keys.AVAILABLE_SPACES] ?: "personal,work,study")
          .split(",")
          .map { it.trim() }
          .filter { it.isNotEmpty() }
          .toMutableSet()
      current.add(clean)
      prefs[Keys.AVAILABLE_SPACES] = current.joinToString(",")
      prefs[Keys.ACTIVE_SPACE] = clean
    }
  }

  suspend fun setThemePreset(preset: AppThemePreset) =
    context.dataStore.edit { it[Keys.THEME_PRESET] = preset.name }

  suspend fun setAccentChoice(accent: AccentChoice) =
    context.dataStore.edit { it[Keys.ACCENT_CHOICE] = accent.name }

  suspend fun setFontSize(size: FontSizeChoice) =
    context.dataStore.edit { it[Keys.FONT_SIZE] = size.name }

  suspend fun setLanguage(language: AppLanguage) =
    context.dataStore.edit { it[Keys.LANGUAGE] = language.name }

  suspend fun addCustomCategory(category: String) {
    val clean = category.trim()
    if (clean.isEmpty()) return
    context.dataStore.edit { prefs ->
      val current =
        (prefs[Keys.CUSTOM_CATEGORIES] ?: "Reflection,Gratitude,Ideas,Dreams,Lessons")
          .split(",")
          .map { it.trim() }
          .filter { it.isNotEmpty() }
          .toMutableList()
      if (!current.contains(clean)) current.add(clean)
      prefs[Keys.CUSTOM_CATEGORIES] = current.joinToString(",")
    }
  }

  suspend fun addCustomRoutine(routine: String) {
    val clean = routine.trim()
    if (clean.isEmpty()) return
    context.dataStore.edit { prefs ->
      val current =
        (prefs[Keys.CUSTOM_ROUTINES] ?: "Morning Sunlight,Deep Focus Block,Evening Review")
          .split(",")
          .map { it.trim() }
          .filter { it.isNotEmpty() }
          .toMutableList()
      if (!current.contains(clean)) current.add(clean)
      prefs[Keys.CUSTOM_ROUTINES] = current.joinToString(",")
    }
  }

  suspend fun toggleDashboardWidget(widgetKey: String) {
    context.dataStore.edit { prefs ->
      val current =
        (prefs[Keys.DASHBOARD_WIDGETS]
          ?: "TIMETABLE,REMINDER,TASKS,GOALS,PROJECTS,DIARY,CREATOR,QUICK_ACTIONS")
          .split(",")
          .map { it.trim() }
          .filter { it.isNotEmpty() }
          .toMutableSet()
      if (!current.add(widgetKey)) current.remove(widgetKey)
      prefs[Keys.DASHBOARD_WIDGETS] = current.joinToString(",")
    }
  }

  suspend fun setMonthlyBudget(amount: Double, currency: String) =
    context.dataStore.edit {
      it[Keys.MONTHLY_BUDGET] = amount.coerceAtLeast(0.0)
      it[Keys.CURRENCY_SYMBOL] = currency.ifBlank { "$" }
    }

  suspend fun saveDiaryDraft(title: String, content: String, category: String) =
    context.dataStore.edit {
      it[Keys.DRAFT_TITLE] = title
      it[Keys.DRAFT_CONTENT] = content
      it[Keys.DRAFT_CATEGORY] = category
    }

  suspend fun updateWaterIntake(count: Int, goal: Int, todayIso: String) =
    context.dataStore.edit {
      it[Keys.WATER_COUNT] = count.coerceAtLeast(0)
      it[Keys.WATER_GOAL] = goal.coerceIn(1, 24)
      it[Keys.WATER_DATE] = todayIso
    }

  suspend fun updateSleepSchedule(bedtime: String, wakeTime: String) =
    context.dataStore.edit {
      it[Keys.SLEEP_BEDTIME] = bedtime
      it[Keys.SLEEP_WAKETIME] = wakeTime
    }

  suspend fun resetAllPreferences() = context.dataStore.edit { it.clear() }
}
