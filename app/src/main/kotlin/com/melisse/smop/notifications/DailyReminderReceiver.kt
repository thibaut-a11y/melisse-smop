package com.melisse.smop.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.melisse.smop.data.local.MelissePreferences

class DailyReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    val settings = MelissePreferences(context).load()
    if (!settings.dailyReminderEnabled) {
      DailyReminderScheduler.cancel(context)
      return
    }
    DailyReminderScheduler.showReminderNotification(context, isTest = false)
    DailyReminderScheduler.syncSchedule(context, settings)
  }
}
