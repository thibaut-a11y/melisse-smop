package com.melisse.smop

import com.melisse.smop.notifications.DailyReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

class DailyReminderSchedulerTest {

  private val zone = ZoneId.of("Europe/Paris")

  @Test
  fun `schedules today when target time is in the future`() {
    val now = ZonedDateTime.of(2026, 12, 19, 14, 30, 0, 0, zone)
    val triggerMs = DailyReminderScheduler.computeNextTriggerMillis(now, hour = 20, minute = 0)
    val trigger = ZonedDateTime.ofInstant(Instant.ofEpochMilli(triggerMs), zone)

    assertEquals(2026, trigger.year)
    assertEquals(12, trigger.monthValue)
    assertEquals(19, trigger.dayOfMonth)
    assertEquals(20, trigger.hour)
    assertEquals(0, trigger.minute)
  }

  @Test
  fun `schedules tomorrow when target time equals current time`() {
    val now = ZonedDateTime.of(2026, 12, 19, 20, 0, 0, 0, zone)
    val triggerMs = DailyReminderScheduler.computeNextTriggerMillis(now, hour = 20, minute = 0)
    val trigger = ZonedDateTime.ofInstant(Instant.ofEpochMilli(triggerMs), zone)

    assertEquals(20, trigger.dayOfMonth)
    assertEquals(20, trigger.hour)
    assertEquals(0, trigger.minute)
  }

  @Test
  fun `schedules tomorrow when target time already passed`() {
    val now = ZonedDateTime.of(2026, 12, 19, 22, 15, 0, 0, zone)
    val triggerMs = DailyReminderScheduler.computeNextTriggerMillis(now, hour = 20, minute = 0)
    val trigger = ZonedDateTime.ofInstant(Instant.ofEpochMilli(triggerMs), zone)

    assertEquals(20, trigger.dayOfMonth)
    assertEquals(20, trigger.hour)
    assertEquals(0, trigger.minute)
  }
}
