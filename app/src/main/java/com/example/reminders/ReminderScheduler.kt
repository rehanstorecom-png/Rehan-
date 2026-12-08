package com.example.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.local.ReminderItem

object ReminderScheduler {
  const val CHANNEL_ID = "inner_space_reminders"
  const val ACTION_TRIGGER = "com.example.ACTION_TRIGGER_REMINDER"
  const val ACTION_SNOOZE = "com.example.ACTION_SNOOZE_REMINDER"
  const val ACTION_DISMISS = "com.example.ACTION_DISMISS_REMINDER"
  const val EXTRA_REMINDER_ID = "reminder_id"
  const val EXTRA_TITLE = "reminder_title"
  const val EXTRA_NOTE = "reminder_note"

  fun ensureNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      val existing = manager.getNotificationChannel(CHANNEL_ID)
      if (existing == null) {
        val channel =
          NotificationChannel(
            CHANNEL_ID,
            "My Inner Space Reminders",
            NotificationManager.IMPORTANCE_HIGH,
          ).apply {
            description = "Scheduled personal reminders, hydration nudges, and study alarms."
          }
        manager.createNotificationChannel(channel)
      }
    }
  }

  fun scheduleReminder(context: Context, item: ReminderItem) {
    ensureNotificationChannel(context)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent =
      Intent(context, ReminderReceiver::class.java).apply {
        action = ACTION_TRIGGER
        putExtra(EXTRA_REMINDER_ID, item.id)
        putExtra(EXTRA_TITLE, item.title)
        putExtra(EXTRA_NOTE, item.note)
      }
    val pending =
      PendingIntent.getBroadcast(
        context,
        item.id.toInt(),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    if (!item.isEnabled) {
      alarmManager.cancel(pending)
      return
    }
    val triggerAt = item.triggerAtMillis.coerceAtLeast(System.currentTimeMillis() + 5_000L)
    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
  }

  fun cancelReminder(context: Context, reminderId: Long) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent =
      Intent(context, ReminderReceiver::class.java).apply {
        action = ACTION_TRIGGER
      }
    val pending =
      PendingIntent.getBroadcast(
        context,
        reminderId.toInt(),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    alarmManager.cancel(pending)
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    nm.cancel(reminderId.toInt())
  }
}
