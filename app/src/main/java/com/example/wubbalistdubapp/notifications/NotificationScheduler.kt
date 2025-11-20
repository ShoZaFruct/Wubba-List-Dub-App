package com.example.wubbalistdubapp.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object NotificationScheduler {

    fun scheduleToday(context: Context, time: LocalTime, owner: String) {
        val now = LocalDateTime.now()
        var trigger = LocalDateTime.of(LocalDate.now(), time)

        // если время уже прошло — ставим на завтра
        if (trigger.isBefore(now)) trigger = trigger.plusDays(1)

        val millis = trigger.atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val alarmMgr = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pending(context, owner)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // На Android 12+ без SCHEDULE_EXACT_ALARM используем не-exact вариант
            alarmMgr.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                millis,
                pi
            )
        } else {
            // На старых версиях можно exact
            alarmMgr.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                millis,
                pi
            )
        }
    }

    private fun pending(context: Context, owner: String): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_OWNER, owner)
        }
        return PendingIntent.getBroadcast(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
