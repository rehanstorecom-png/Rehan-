package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    DiaryEntry::class,
    VoiceNote::class,
    PlannerTask::class,
    ReminderItem::class,
    TimetableSlot::class,
    ContentItem::class,
    StudyItem::class,
    HabitItem::class,
    GoalItem::class,
    ProjectItem::class,
    ProjectTask::class,
    FinanceEntry::class,
    AssistantMessage::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class InnerSpaceDatabase : RoomDatabase() {
  abstract fun dao(): InnerSpaceDao

  companion object {
    @Volatile private var INSTANCE: InnerSpaceDatabase? = null

    fun getInstance(context: Context): InnerSpaceDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance =
          Room.databaseBuilder(
              context.applicationContext,
              InnerSpaceDatabase::class.java,
              "my_inner_space.db",
            )
            .fallbackToDestructiveMigration(true)
            .build()
        INSTANCE = instance
        instance
      }
    }
  }
}
