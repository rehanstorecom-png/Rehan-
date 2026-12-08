package com.example.data.backup

import com.example.data.local.*
import org.json.JSONArray
import org.json.JSONObject

object JsonBackupManager {
  private const val BACKUP_VERSION = 1

  suspend fun exportSpaceToJson(dao: InnerSpaceDao, spaceId: String): String {
    val root = JSONObject()
    root.put("app", "My Inner Space")
    root.put("backupVersion", BACKUP_VERSION)
    root.put("spaceId", spaceId)
    root.put("exportedAt", System.currentTimeMillis())

    root.put("diary", JSONArray().apply {
      dao.getDiaryOnce(spaceId).forEach { e ->
        put(JSONObject().apply {
          put("title", e.title)
          put("content", e.content)
          put("category", e.category)
          put("mood", e.mood)
          put("dateIso", e.dateIso)
          put("isFavorite", e.isFavorite)
          put("updatedAt", e.updatedAt)
        })
      }
    })

    root.put("voiceNotes", JSONArray().apply {
      dao.getVoiceNotesOnce(spaceId).forEach { v ->
        put(JSONObject().apply {
          put("title", v.title)
          put("filePath", v.filePath)
          put("durationMs", v.durationMs)
          put("transcript", v.transcript)
          put("createdAt", v.createdAt)
        })
      }
    })

    root.put("tasks", JSONArray().apply {
      dao.getTasksOnce(spaceId).forEach { t ->
        put(JSONObject().apply {
          put("title", t.title)
          put("notes", t.notes)
          put("dateIso", t.dateIso)
          put("timeLabel", t.timeLabel)
          put("deadlineIso", t.deadlineIso)
          put("priority", t.priority)
          put("repeatRule", t.repeatRule)
          put("isCompleted", t.isCompleted)
          put("createdAt", t.createdAt)
        })
      }
    })

    root.put("reminders", JSONArray().apply {
      dao.getRemindersOnce(spaceId).forEach { r ->
        put(JSONObject().apply {
          put("title", r.title)
          put("note", r.note)
          put("triggerAtMillis", r.triggerAtMillis)
          put("repeatType", r.repeatType)
          put("isEnabled", r.isEnabled)
        })
      }
    })

    root.put("timetable", JSONArray().apply {
      dao.getTimetableOnce(spaceId).forEach { s ->
        put(JSONObject().apply {
          put("dayOfWeek", s.dayOfWeek)
          put("startTime", s.startTime)
          put("endTime", s.endTime)
          put("title", s.title)
          put("category", s.category)
          put("notes", s.notes)
        })
      }
    })

    root.put("content", JSONArray().apply {
      dao.getContentItemsOnce(spaceId).forEach { c ->
        put(JSONObject().apply {
          put("title", c.title)
          put("platform", c.platform)
          put("stage", c.stage)
          put("scheduledDateIso", c.scheduledDateIso)
          put("scriptNotes", c.scriptNotes)
          put("assetType", c.assetType)
        })
      }
    })

    root.put("study", JSONArray().apply {
      dao.getStudyItemsOnce(spaceId).forEach { st ->
        put(JSONObject().apply {
          put("subject", st.subject)
          put("chapter", st.chapter)
          put("itemType", st.itemType)
          put("dueDateIso", st.dueDateIso)
          put("progressPercent", st.progressPercent)
          put("isCompleted", st.isCompleted)
          put("notes", st.notes)
        })
      }
    })

    root.put("habits", JSONArray().apply {
      dao.getHabitsOnce(spaceId).forEach { h ->
        put(JSONObject().apply {
          put("title", h.title)
          put("category", h.category)
          put("targetLabel", h.targetLabel)
          put("streakCount", h.streakCount)
          put("lastCheckedDateIso", h.lastCheckedDateIso)
          put("totalCheckIns", h.totalCheckIns)
        })
      }
    })

    root.put("goals", JSONArray().apply {
      dao.getGoalsOnce(spaceId).forEach { g ->
        put(JSONObject().apply {
          put("title", g.title)
          put("horizon", g.horizon)
          put("domain", g.domain)
          put("targetDateIso", g.targetDateIso)
          put("progressPercent", g.progressPercent)
          put("milestonesText", g.milestonesText)
          put("isCompleted", g.isCompleted)
        })
      }
    })

    root.put("projects", JSONArray().apply {
      val tasksByProject = dao.getProjectTasksOnce(spaceId).groupBy { it.projectId }
      dao.getProjectsOnce(spaceId).forEach { p ->
        put(JSONObject().apply {
          put("title", p.title)
          put("description", p.description)
          put("deadlineIso", p.deadlineIso)
          put("status", p.status)
          put("createdAt", p.createdAt)
          put("subtasks", JSONArray().apply {
            tasksByProject[p.id].orEmpty().forEach { pt ->
              put(JSONObject().apply {
                put("title", pt.title)
                put("isDone", pt.isDone)
              })
            }
          })
        })
      }
    })

    root.put("finance", JSONArray().apply {
      dao.getFinanceEntriesOnce(spaceId).forEach { f ->
        put(JSONObject().apply {
          put("title", f.title)
          put("amount", f.amount)
          put("entryType", f.entryType)
          put("category", f.category)
          put("dateIso", f.dateIso)
          put("notes", f.notes)
        })
      }
    })

    return root.toString(2)
  }

  suspend fun importJsonIntoSpace(dao: InnerSpaceDao, jsonString: String, targetSpaceId: String): Int {
    val root = JSONObject(jsonString)
    var importedCount = 0

    root.optJSONArray("diary")?.let { arr ->
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        dao.upsertDiary(
          DiaryEntry(
            spaceId = targetSpaceId,
            title = o.optString("title", "Untitled"),
            content = o.optString("content", ""),
            category = o.optString("category", "Reflection"),
            mood = o.optString("mood", "Calm"),
            dateIso = o.optString("dateIso", ""),
            isFavorite = o.optBoolean("isFavorite", false),
            updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
          )
        )
        importedCount++
      }
    }

    root.optJSONArray("tasks")?.let { arr ->
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        dao.upsertTask(
          PlannerTask(
            spaceId = targetSpaceId,
            title = o.optString("title", "Task"),
            notes = o.optString("notes", ""),
            dateIso = o.optString("dateIso", ""),
            timeLabel = o.optString("timeLabel", ""),
            deadlineIso = o.optString("deadlineIso", ""),
            priority = o.optString("priority", "MEDIUM"),
            repeatRule = o.optString("repeatRule", "NONE"),
            isCompleted = o.optBoolean("isCompleted", false),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
          )
        )
        importedCount++
      }
    }

    root.optJSONArray("reminders")?.let { arr ->
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        dao.upsertReminder(
          ReminderItem(
            spaceId = targetSpaceId,
            title = o.optString("title", "Reminder"),
            note = o.optString("note", ""),
            triggerAtMillis = o.optLong("triggerAtMillis", System.currentTimeMillis() + 3_600_000L),
            repeatType = o.optString("repeatType", "ONCE"),
            isEnabled = o.optBoolean("isEnabled", true),
          )
        )
        importedCount++
      }
    }

    root.optJSONArray("timetable")?.let { arr ->
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        dao.upsertTimetableSlot(
          TimetableSlot(
            spaceId = targetSpaceId,
            dayOfWeek = o.optInt("dayOfWeek", 1).coerceIn(1, 7),
            startTime = o.optString("startTime", "09:00"),
            endTime = o.optString("endTime", "10:00"),
            title = o.optString("title", "Activity"),
            category = o.optString("category", "CUSTOM"),
            notes = o.optString("notes", ""),
          )
        )
        importedCount++
      }
    }

    root.optJSONArray("content")?.let { arr ->
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        dao.upsertContentItem(
          ContentItem(
            spaceId = targetSpaceId,
            title = o.optString("title", "Content"),
            platform = o.optString("platform", "YOUTUBE"),
            stage = o.optString("stage", "IDEA"),
            scheduledDateIso = o.optString("scheduledDateIso", ""),
            scriptNotes = o.optString("scriptNotes", ""),
            assetType = o.optString("assetType", "Video"),
          )
        )
        importedCount++
      }
    }

    root.optJSONArray("study")?.let { arr ->
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        dao.upsertStudyItem(
          StudyItem(
            spaceId = targetSpaceId,
            subject = o.optString("subject", "General"),
            chapter = o.optString("chapter", "Topic"),
            itemType = o.optString("itemType", "CHAPTER"),
            dueDateIso = o.optString("dueDateIso", ""),
            progressPercent = o.optInt("progressPercent", 0).coerceIn(0, 100),
            isCompleted = o.optBoolean("isCompleted", false),
            notes = o.optString("notes", ""),
          )
        )
        importedCount++
      }
    }

    root.optJSONArray("habits")?.let { arr ->
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        dao.upsertHabit(
          HabitItem(
            spaceId = targetSpaceId,
            title = o.optString("title", "Habit"),
            category = o.optString("category", "CUSTOM"),
            targetLabel = o.optString("targetLabel", "Daily"),
            streakCount = o.optInt("streakCount", 0),
            lastCheckedDateIso = o.optString("lastCheckedDateIso", ""),
            totalCheckIns = o.optInt("totalCheckIns", 0),
          )
        )
        importedCount++
      }
    }

    root.optJSONArray("goals")?.let { arr ->
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        dao.upsertGoal(
          GoalItem(
            spaceId = targetSpaceId,
            title = o.optString("title", "Goal"),
            horizon = o.optString("horizon", "SHORT_TERM"),
            domain = o.optString("domain", "PERSONAL_DEV"),
            targetDateIso = o.optString("targetDateIso", ""),
            progressPercent = o.optInt("progressPercent", 0).coerceIn(0, 100),
            milestonesText = o.optString("milestonesText", ""),
            isCompleted = o.optBoolean("isCompleted", false),
          )
        )
        importedCount++
      }
    }

    root.optJSONArray("projects")?.let { arr ->
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        val projectId =
          dao.upsertProject(
            ProjectItem(
              spaceId = targetSpaceId,
              title = o.optString("title", "Project"),
              description = o.optString("description", ""),
              deadlineIso = o.optString("deadlineIso", ""),
              status = o.optString("status", "TODO"),
              createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            )
          )
        importedCount++
        o.optJSONArray("subtasks")?.let { sub ->
          for (j in 0 until sub.length()) {
            val st = sub.getJSONObject(j)
            dao.upsertProjectTask(
              ProjectTask(
                projectId = projectId,
                spaceId = targetSpaceId,
                title = st.optString("title", "Task"),
                isDone = st.optBoolean("isDone", false),
              )
            )
          }
        }
      }
    }

    root.optJSONArray("finance")?.let { arr ->
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        dao.upsertFinanceEntry(
          FinanceEntry(
            spaceId = targetSpaceId,
            title = o.optString("title", "Entry"),
            amount = o.optDouble("amount", 0.0),
            entryType = o.optString("entryType", "EXPENSE"),
            category = o.optString("category", "General"),
            dateIso = o.optString("dateIso", ""),
            notes = o.optString("notes", ""),
          )
        )
        importedCount++
      }
    }

    return importedCount
  }
}
