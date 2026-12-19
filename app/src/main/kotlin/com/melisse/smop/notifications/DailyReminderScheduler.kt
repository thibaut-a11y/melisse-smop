package com.melisse.smop.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.melisse.smop.MainActivity
import com.melisse.smop.R
import com.melisse.smop.data.local.MelisseDatabaseHelper
import com.melisse.smop.domain.model.AppSettings
import java.time.LocalDate
import java.time.ZonedDateTime

object DailyReminderScheduler {
  const val CHANNEL_ID = "melisse_daily_reminder"
  const val NOTIFICATION_ID = 1401
  const val ALARM_REQUEST_CODE = 1402
  const val EXTRA_OPEN_TAB = "melisse_open_tab"

  fun computeNextTriggerMillis(now: ZonedDateTime, hour: Int, minute: Int): Long {
    val safeHour = hour.coerceIn(0, 23)
    val safeMinute = minute.coerceIn(0, 59)
    val candidate = now
      .withHour(safeHour)
      .withMinute(safeMinute)
      .withSecond(0)
      .withNano(0)
    val next = if (candidate.isAfter(now)) candidate else candidate.plusDays(1)
    return next.toInstant().toEpochMilli()
  }

  fun ensureNotificationChannel(context: Context) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    val channel = NotificationChannel(
      CHANNEL_ID,
      "Rappel quotidien",
      NotificationManager.IMPORTANCE_DEFAULT
    ).apply {
      description = "Rappel chaque jour pour noter votre flux, votre ressenti et vos symptômes."
    }
    manager.createNotificationChannel(channel)
  }

  fun hasNotificationPermission(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
    return ContextCompat.checkSelfPermission(
      context,
      Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED
  }

  fun syncSchedule(context: Context, settings: AppSettings) {
    val appContext = context.applicationContext
    ensureNotificationChannel(appContext)
    if (!settings.dailyReminderEnabled) {
      cancel(appContext)
      return
    }

    val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val triggerAt = computeNextTriggerMillis(
      now = ZonedDateTime.now(),
      hour = settings.dailyReminderHour,
      minute = settings.dailyReminderMinute
    )
    val pendingIntent = buildAlarmPendingIntent(appContext)

    val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
    if (canExact) {
      val exactAttempt = runCatching {
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      }
      if (exactAttempt.isFailure) {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      }
    } else {
      alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    }
  }

  fun cancel(context: Context) {
    val appContext = context.applicationContext
    val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    alarmManager.cancel(buildAlarmPendingIntent(appContext))
  }

  @SuppressLint("MissingPermission")
  fun showReminderNotification(context: Context, isTest: Boolean = false): Boolean {
    val appContext = context.applicationContext
    ensureNotificationChannel(appContext)
    if (!hasNotificationPermission(appContext)) return false

    val hasTodayEntry = runCatching {
      MelisseDatabaseHelper(appContext).hasAnyLogForDate(LocalDate.now())
    }.getOrDefault(false)

    val (title, message) = when {
      isTest -> "Rappel Mélisse activé" to
        "Vous recevrez un rappel chaque jour à l'heure choisie pour noter votre flux et votre ressenti."
      hasTodayEntry -> "Point Mélisse du soir" to
        "Complétez votre suivi du jour si besoin (flux, ressenti ou symptômes)."
      else -> "Petit point Mélisse du jour" to
        "Prenez 30 secondes pour noter votre flux, votre ressenti et vos symptômes."
    }

    val openIntent = Intent(appContext, MainActivity::class.java).apply {
      putExtra(EXTRA_OPEN_TAB, "JOURNAL")
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
    }
    val contentIntent = PendingIntent.getActivity(
      appContext,
      NOTIFICATION_ID,
      openIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_notification_melisse)
      .setContentTitle(title)
      .setContentText(message)
      .setStyle(NotificationCompat.BigTextStyle().bigText(message))
      .setAutoCancel(true)
      .setCategory(NotificationCompat.CATEGORY_REMINDER)
      .setPriority(NotificationCompat.PRIORITY_DEFAULT)
      .setContentIntent(contentIntent)
      .build()

    NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
    return true
  }

  private fun buildAlarmPendingIntent(context: Context): PendingIntent {
    val intent = Intent(context, DailyReminderReceiver::class.java)
    return PendingIntent.getBroadcast(
      context,
      ALARM_REQUEST_CODE,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
  }
}
