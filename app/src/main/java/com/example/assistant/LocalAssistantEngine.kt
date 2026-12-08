package com.example.assistant

import com.example.data.local.AppLanguage
import com.example.data.local.DiaryEntry
import com.example.data.local.GoalItem
import com.example.data.local.PlannerTask
import com.example.data.local.ReminderItem
import com.example.data.local.TimetableSlot
import com.example.data.repository.InnerSpaceRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class AssistantResponse(
  val reply: String,
  val actionTaken: String? = null,
)

/**
 * Clean abstraction so an optional external AI API provider can be plugged in later
 * without changing the UI or requiring paid credentials by default.
 */
interface AssistantProvider {
  val modeLabel: String
  suspend fun handleQuery(
    input: String,
    language: AppLanguage,
    spaceId: String,
  ): AssistantResponse
}

class LocalRuleBasedAssistant(
  private val repository: InnerSpaceRepository,
  private val onReminderCreated: (ReminderItem) -> Unit,
) : AssistantProvider {

  override val modeLabel: String = "Local Rule-Based Engine (Free • Offline)"

  override suspend fun handleQuery(
    input: String,
    language: AppLanguage,
    spaceId: String,
  ): AssistantResponse {
    val raw = input.trim()
    val lower = raw.lowercase(Locale.ROOT)
    val todayIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    // 1. Create Task commands (EN / Roman Urdu / Urdu / Hindi)
    val taskPrefixes = listOf(
      "add task ", "create task ", "new task ", "task: ", "todo: ",
      "task banao ", "kaam likho ", "task add karo ", "ٹاسک ", "کام ", "टास्क "
    )
    val matchedTaskPrefix = taskPrefixes.firstOrNull { lower.startsWith(it) }
    if (matchedTaskPrefix != null) {
      val title = raw.substring(matchedTaskPrefix.length).trim()
      if (title.isNotEmpty()) {
        repository.upsertTask(
          PlannerTask(
            spaceId = spaceId,
            title = title,
            dateIso = todayIso,
            priority = if (lower.contains("urgent") || lower.contains("zaroori")) "HIGH" else "MEDIUM",
          )
        )
        val reply = when (language) {
          AppLanguage.URDU -> "آپ کا ٹاسک محفوظ کر لیا گیا ہے: \"$title\" (آج کے پلانر میں شامل کر دیا گیا)۔"
          AppLanguage.HINDI -> "आपका टास्क सेव हो गया है: \"$title\" (आज के प्लानर में जोड़ा गया)।"
          AppLanguage.ROMAN_URDU -> "Aapka task save ho gaya hai: \"$title\" (Aaj ke Daily Planner mein add kar diya gaya)."
          AppLanguage.ENGLISH -> "Task added to today's Daily Planner: \"$title\"."
        }
        return AssistantResponse(reply, actionTaken = "Task Created")
      }
    }

    // 2. Create Reminder commands
    if (lower.startsWith("remind ") || lower.startsWith("yaad ") || lower.startsWith("alarm ") ||
      lower.contains("یاد دلا") || lower.contains("रिमाइंड")
    ) {
      val minutesMatch = Regex("(\\d+)\\s*(min|minute|minutes|منٹ|मिनट)").find(lower)
      val mins = minutesMatch?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 30
      val cleanedTitle =
        raw.replace(Regex("(?i)^(remind me to|remind me|remind|yaad dilao|yaad dilaen|alarm set karo)\\s*"), "")
          .replace(Regex("(?i)in \\d+\\s*(min|minute|minutes)\\s*(to)?\\s*"), "")
          .trim()
          .ifBlank { "Personal Reminder" }
      val triggerAt = System.currentTimeMillis() + mins * 60_000L
      val item = ReminderItem(
        spaceId = spaceId,
        title = cleanedTitle,
        note = "Created by Local Rule-Based Assistant",
        triggerAtMillis = triggerAt,
        repeatType = "ONCE",
        isEnabled = true,
      )
      val id = repository.upsertReminder(item)
      onReminderCreated(item.copy(id = id))
      val timeStr = SimpleDateFormat("hh:mm a", Locale.US).format(Date(triggerAt))
      val reply = when (language) {
        AppLanguage.URDU -> "ریمائنڈر سیٹ ہو گیا: \"$cleanedTitle\" ($timeStr پر، $mins منٹ بعد)۔"
        AppLanguage.HINDI -> "रिमाइंडर सेट हो गया: \"$cleanedTitle\" ($timeStr पर, $mins मिनट बाद)।"
        AppLanguage.ROMAN_URDU -> "Reminder set kar diya gaya: \"$cleanedTitle\" ($timeStr par, $mins min baad)."
        AppLanguage.ENGLISH -> "Reminder scheduled for $timeStr (in $mins min): \"$cleanedTitle\"."
      }
      return AssistantResponse(reply, actionTaken = "Reminder Scheduled")
    }

    // 3. Summarize / Show Tasks
    if (lower.contains("task") || lower.contains("todo") || lower.contains("summarize") ||
      lower.contains("kaam") || lower.contains("ٹاسک") || lower.contains("کام") || lower.contains("टास्क")
    ) {
      val tasks = repository.getTasksOnce(spaceId)
      val pending = tasks.filter { !it.isCompleted }
      val done = tasks.count { it.isCompleted }
      val topPending = pending.take(5).joinToString("\n") { "• [${it.priority}] ${it.title}" }
      val reply = when (language) {
        AppLanguage.URDU ->
          "ٹاسک خلاصہ: کل ${tasks.size} ٹاسکس ہیں (${done} مکمل، ${pending.size} باقی)۔\n" +
            if (pending.isEmpty()) "آج کوئی باقی ٹاسک نہیں!" else "اہم باقی ٹاسکس:\n$topPending"
        AppLanguage.HINDI ->
          "टास्क सारांश: कुल ${tasks.size} टास्क (${done} पूरे, ${pending.size} बाकी)।\n" +
            if (pending.isEmpty()) "कोई पेंडिंग टास्क नहीं है!" else "प्रमुख बाकी टास्क:\n$topPending"
        AppLanguage.ROMAN_URDU ->
          "Tasks Summary: Total ${tasks.size} tasks (${done} complete, ${pending.size} pending).\n" +
            if (pending.isEmpty()) "Sab tasks complete hain!" else "Pending tasks:\n$topPending"
        AppLanguage.ENGLISH ->
          "Task Summary (Local Data): ${tasks.size} total • $done completed • ${pending.size} pending.\n" +
            if (pending.isEmpty()) "You have no pending tasks!" else "Next up:\n$topPending"
      }
      return AssistantResponse(reply)
    }

    // 4. Find Reminders
    if (lower.contains("remind") || lower.contains("alarm") || lower.contains("ریمائنڈر") || lower.contains("रिमाइंडर")) {
      val reminders = repository.getRemindersOnce(spaceId).filter { it.isEnabled }
      val fmt = SimpleDateFormat("MMM d, hh:mm a", Locale.US)
      val listText = reminders.take(5).joinToString("\n") { "• ${it.title} — ${fmt.format(Date(it.triggerAtMillis))} (${it.repeatType})" }
      val reply = when (language) {
        AppLanguage.URDU -> if (reminders.isEmpty()) "کوئی فعال ریمائنڈر موجود نہیں۔" else "فعال ریمائنڈرز:\n$listText"
        AppLanguage.HINDI -> if (reminders.isEmpty()) "कोई सक्रिय रिमाइंडर नहीं है।" else "सक्रिय रिमाइंडर्स:\n$listText"
        AppLanguage.ROMAN_URDU -> if (reminders.isEmpty()) "Koi active reminder nahi mila." else "Active reminders:\n$listText"
        AppLanguage.ENGLISH -> if (reminders.isEmpty()) "No active reminders found." else "Active reminders:\n$listText"
      }
      return AssistantResponse(reply)
    }

    // 5. Search Diary Entries
    if (lower.contains("diary") || lower.contains("journal") || lower.contains("note") ||
      lower.contains("ڈائری") || lower.contains("डायरी")
    ) {
      val queryWord =
        lower
          .replace(Regex("(?i)(search|find|show|diary|journal|entries|entry|dhundo|dikhao|डायरी|ڈائری)"), "")
          .trim()
      val entries = repository.getDiaryOnce(spaceId)
      val matches: List<DiaryEntry> =
        if (queryWord.isBlank()) entries.take(4)
        else entries.filter {
          it.title.contains(queryWord, ignoreCase = true) ||
            it.content.contains(queryWord, ignoreCase = true) ||
            it.category.contains(queryWord, ignoreCase = true)
        }.take(5)
      val body = matches.joinToString("\n") { "• ${it.dateIso}: ${it.title} [${it.category}]" }
      val reply = when (language) {
        AppLanguage.URDU -> if (matches.isEmpty()) "ڈائری میں کوئی مماثل اندراج نہیں ملا۔" else "ڈائری کے اندراجات:\n$body"
        AppLanguage.HINDI -> if (matches.isEmpty()) "डायरी में कोई मिलता-जुलता नोट नहीं मिला।" else "डायरी नोट्स:\n$body"
        AppLanguage.ROMAN_URDU -> if (matches.isEmpty()) "Diary mein koi matching entry nahi mili." else "Diary entries:\n$body"
        AppLanguage.ENGLISH -> if (matches.isEmpty()) "No matching diary entries found." else "Matching diary entries:\n$body"
      }
      return AssistantResponse(reply)
    }

    // 6. Goals & Progress
    if (lower.contains("goal") || lower.contains("dream") || lower.contains("progress") ||
      lower.contains("خواب") || lower.contains("مقصد") || lower.contains("लक्ष्य")
    ) {
      val goals: List<GoalItem> = repository.getGoalsOnce(spaceId)
      val listText = goals.take(5).joinToString("\n") { "• ${it.title} (${it.progressPercent}% • ${it.domain})" }
      val reply = when (language) {
        AppLanguage.URDU -> if (goals.isEmpty()) "ابھی کوئی ہدف شامل نہیں کیا گیا۔" else "آپ کے اہداف اور پیش رفت:\n$listText"
        AppLanguage.HINDI -> if (goals.isEmpty()) "अभी कोई लक्ष्य नहीं जोड़ा गया है।" else "आपके लक्ष्य और प्रगति:\n$listText"
        AppLanguage.ROMAN_URDU -> if (goals.isEmpty()) "Abhi koi goal add nahi kiya gaya." else "Aapke goals aur progress:\n$listText"
        AppLanguage.ENGLISH -> if (goals.isEmpty()) "No goals added yet. Open Life -> Goals to set your first milestone." else "Your goals & progress:\n$listText"
      }
      return AssistantResponse(reply)
    }

    // 7. Organize / Suggest Realistic Schedule
    if (lower.contains("schedule") || lower.contains("plan") || lower.contains("timetable") ||
      lower.contains("study") || lower.contains("شیڈول") || lower.contains("प्लान") || lower.contains("waqt")
    ) {
      val dayOfWeek = ((Calendar.getInstance().get(Calendar.DAY_OF_WEEK) + 5) % 7) + 1
      val slots: List<TimetableSlot> = repository.getTimetableOnce(spaceId).filter { it.dayOfWeek == dayOfWeek }
      val pendingTasks = repository.getTasksOnce(spaceId).filter { !it.isCompleted }.take(3)
      val timetablePreview =
        if (slots.isEmpty()) "No fixed timetable blocks today."
        else slots.joinToString("\n") { "• ${it.startTime}-${it.endTime}: ${it.title} (${it.category})" }
      val taskSuggestions =
        if (pendingTasks.isEmpty()) "Add tasks to Daily Planner to slot them into focus blocks."
        else pendingTasks.mapIndexed { idx, t -> "${idx + 1}. 45m focus block -> ${t.title}" }.joinToString("\n")

      val reply = when (language) {
        AppLanguage.URDU ->
          "آج کا شیڈول مشورہ (آف لائن رول بیسڈ):\n$timetablePreview\n\nتجویز کردہ فوکس بلاکس:\n$taskSuggestions\n• ہر 45 منٹ بعد 10 منٹ آرام اور پانی پئیں۔"
        AppLanguage.HINDI ->
          "आज का यथार्थवादी शेड्यूल (ऑफ़लाइन नियम-आधारित):\n$timetablePreview\n\nसुझाए गए फोकस ब्लॉक:\n$taskSuggestions\n• हर 45 मिनट के बाद 10 मिनट का ब्रेक लें।"
        AppLanguage.ROMAN_URDU ->
          "Aaj ka realistic schedule (Offline Rule-Based):\n$timetablePreview\n\nRecommended Focus Blocks:\n$taskSuggestions\n• Har 45 min baad 10 min break aur paani zaroor piyen."
        AppLanguage.ENGLISH ->
          "Realistic Schedule Suggestion (Rule-Based Offline Mode):\n$timetablePreview\n\nSuggested Focus Blocks:\n$taskSuggestions\n• Keep a 10-min break + hydration check every 45 minutes."
      }
      return AssistantResponse(reply)
    }

    // 8. Honest Default Help Guide (never pretends to be generative LLM!)
    val helpReply = when (language) {
      AppLanguage.URDU ->
        "میں لوکل رول بیسڈ اسسٹنٹ ہوں (مفت اور آف لائن، کوئی پیڈ API استعمال نہیں ہو رہی)۔ آپ یہ کمانڈز لکھ سکتے ہیں:\n" +
          "• ٹاسک کتاب پڑھنا\n• یاد دلاؤ 20 منٹ بعد پانی پینا\n• میرے ٹاسکس دکھاؤ\n• ڈائری تلاش کرو\n• میرے مقاصد دکھاؤ\n• آج کا شیڈول بناؤ"
      AppLanguage.HINDI ->
        "मैं लोकल नियम-आधारित असिस्टेंट हूँ (मुफ़्त और ऑफ़लाइन, बिना किसी पेड API के)। आप ये कमांड लिख सकते हैं:\n" +
          "• add task नोट्स रिवाइज करें\n• remind me in 20 minutes to stretch\n• show my tasks\n• search diary\n• show goals\n• suggest schedule"
      AppLanguage.ROMAN_URDU ->
        "Main Local Rule-Based Assistant hoon (Free & Offline — koi paid AI API nahi). Yeh commands try karein:\n" +
          "• task banao Video script likhni hai\n• yaad dilao 25 min baad paani peena\n• mere tasks dikhao\n• diary dhundo gratitude\n• mere goals dikhao\n• aaj ka schedule suggest karo"
      AppLanguage.ENGLISH ->
        "I am your Local Rule-Based Assistant (100% Free & Offline — no external LLM API is called). Try these real commands:\n" +
          "• add task Finish study notes\n• remind me in 20 minutes to drink water\n• show my tasks\n• search diary gratitude\n• show my goals\n• suggest schedule"
    }
    return AssistantResponse(helpReply)
  }
}
