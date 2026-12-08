package com.example.reminders

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.InnerSpaceDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val reminderId = intent.getLongExtra(ReminderScheduler.EXTRA_REMINDER_ID, -1L)
    val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "My Inner Space Reminder"
    val note = intent.getStringExtra(ReminderScheduler.EXTRA_NOTE) ?: "Time for your scheduled activity."

    when (intent.action) {
      ReminderScheduler.ACTION_TRIGGER -> {
        showNotification(context, reminderId, title, note)
        rescheduleIfRepeating(context, reminderId)
      }
      ReminderScheduler.ACTION_SNOOZE -> {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(reminderId.toInt())
        if (reminderId > 0) {
          val pendingResult = goAsync()
          CoroutineScope(Dispatchers.IO).launch {
            try {
              val dao = InnerSpaceDatabase.getInstance(context).dao()
              val item = dao.getReminderById(reminderId)
              if (item != null) {
                val updated =
                  item.copy(
                    triggerAtMillis = System.currentTimeMillis() + 10 * 60_000L,
                    isSnoozed = true,
                    isEnabled = true,
                  )
                dao.upsertReminder(updated)
                ReminderScheduler.scheduleReminder(context, updated)
              }
            } finally {
              pendingResult.finish()
            }
          }
        }
      }
      ReminderScheduler.ACTION_DISMISS -> {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(reminderId.toInt())
        if (reminderId > 0) {
          val pendingResult = goAsync()
          CoroutineScope(Dispatchers.IO).launch {
            try {
              val dao = InnerSpaceDatabase.getInstance(context).dao()
              val item = dao.getReminderById(reminderId)
              if (item != null && item.repeatType == "ONCE") {
                dao.upsertReminder(item.copy(isEnabled = false, isSnoozed = false))
              }
            } finally {
              pendingResult.finish()
            }
          }
        }
      }
    }
  }

  private fun rescheduleIfRepeating(context: Context, reminderId: Long) {
    if (reminderId <= 0) return
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val dao = InnerSpaceDatabase.getInstance(context).dao()
        val item = dao.getReminderById(reminderId) ?: return@launch
        val nextMillis =
          when (item.repeatType) {
            "DAILY" -> item.triggerAtMillis + 24L * 60 * 60 * 1000
            "WEEKLY" -> item.triggerAtMillis + 7L * 24 * 60 * 60 * 1000
            else -> null
          }
        if (nextMillis != null && item.isEnabled) {
          val updated = item.copy(triggerAtMillis = nextMillis, isSnoozed = false)
          dao.upsertReminder(updated)
          ReminderScheduler.scheduleReminder(context, updated)
        }
      } finally {
        pendingResult.finish()
      }
    }
  }

  private fun showNotification(context: Context, reminderId: Long, title: String, note: String) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted =
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
      if (!granted) return
    }
    ReminderScheduler.ensureNotificationChannel(context)
    val openAppIntent =
      PendingIntent.getActivity(
        context,
        reminderId.toInt(),
        Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    val snoozePending =
      PendingIntent.getBroadcast(
        context,
        (reminderId + 10_000).toInt(),
        Intent(context, ReminderReceiver::class.java).apply {
          action = ReminderScheduler.ACTION_SNOOZE
          putExtra(ReminderScheduler.EXTRA_REMINDER_ID, reminderId)
          putExtra(ReminderScheduler.EXTRA_TITLE, title)
          putExtra(ReminderScheduler.EXTRA_NOTE, note)
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    val dismissPending =
      PendingIntent.getBroadcast(
        context,
        (reminderId + 20_000).toInt(),
        Intent(context, ReminderReceiver::class.java).apply {
          action = ReminderScheduler.ACTION_DISMISS
          putExtra(ReminderScheduler.EXTRA_REMINDER_ID, reminderId)
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val notification =
      NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(title)
        .setContentText(note.ifBlank { "Scheduled reminder in My Inner Space" })
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(openAppIntent)
        .addAction(0, "Snooze 10m", snoozePending)
        .addAction(0, "Dismiss", dismissPending)
        .build()

    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    manager.notify(reminderId.toInt(), notification)
  }
}
