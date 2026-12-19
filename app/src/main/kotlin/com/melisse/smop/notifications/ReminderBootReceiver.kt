package com.melisse.smop.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.melisse.smop.data.local.MelissePreferences

class ReminderBootReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    val action = intent?.action ?: return
    if (
      action == Intent.ACTION_BOOT_COMPLETED ||
      action == Intent.ACTION_MY_PACKAGE_REPLACED ||
      action == Intent.ACTION_TIME_CHANGED ||
      action == Intent.ACTION_TIMEZONE_CHANGED
    ) {
      val settings = MelissePreferences(context).load()
      DailyReminderScheduler.syncSchedule(context, settings)
    }
  }
}
