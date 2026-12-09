package com.tanjir.prayertimesbd

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

private val DhakaZone: ZoneId = ZoneId.of("Asia/Dhaka")
private const val PREFS = "prayer_prefs"
const val EXTRA_PRAYER = "prayer_name"

fun selectedDistrict(context: Context): District {
    val name = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("district", null)
    return districts.firstOrNull { it.name == name } ?: districts.first { it.name == "মানিকগঞ্জ" }
}

fun enabledAlarms(context: Context): Set<String> =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet("alarms", emptySet()) ?: emptySet()

object PrayerAlarmScheduler {

    /** Re-sync every prayer's alarm with the saved district and toggles. */
    fun rescheduleAll(context: Context) {
        val district = selectedDistrict(context)
        val enabled = enabledAlarms(context)
        for (prayer in calculate(district, LocalDate.now(DhakaZone))) {
            if (prayer.name in enabled) scheduleNext(context, prayer.name) else cancel(context, prayer.name)
        }
    }

    /** Schedule the next occurrence (today if still ahead, otherwise tomorrow) at the exact start time. */
    fun scheduleNext(context: Context, prayerName: String) {
        val district = selectedDistrict(context)
        val today = LocalDate.now(DhakaZone)
        val todaysPrayer = calculate(district, today).firstOrNull { it.name == prayerName } ?: return
        val triggerDate: LocalDate
        val start: LocalTime
        if (LocalTime.now(DhakaZone) < todaysPrayer.start) {
            triggerDate = today
            start = todaysPrayer.start
        } else {
            triggerDate = today.plusDays(1)
            start = calculate(district, triggerDate).first { it.name == prayerName }.start
        }
        val triggerMillis = triggerDate.atTime(start).atZone(DhakaZone).toInstant().toEpochMilli()
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = pendingIntent(context, prayerName)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
            // Exact-alarm permission not granted yet: fall back so the alarm still fires,
            // and it becomes exact as soon as the permission is allowed.
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
        }
    }

    fun cancel(context: Context, prayerName: String) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pendingIntent(context, prayerName))
    }

    private fun pendingIntent(context: Context, prayerName: String): PendingIntent {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).putExtra(EXTRA_PRAYER, prayerName)
        return PendingIntent.getBroadcast(
            context, prayerName.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val name = intent.getStringExtra(EXTRA_PRAYER) ?: return
        showPrayerNotification(context, name)
        // Chain the same prayer for tomorrow so the alarm repeats daily.
        if (name in enabledAlarms(context)) PrayerAlarmScheduler.scheduleNext(context, name)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            PrayerAlarmScheduler.rescheduleAll(context)
        }
    }
}

private fun genitive(name: String): String = when (name) {
    "ফজর" -> "ফজরের"
    "যুহর" -> "যুহরের"
    "আসর" -> "আসরের"
    "মাগরিব" -> "মাগরিবের"
    "ইশা" -> "ইশার"
    else -> name
}

fun showPrayerNotification(context: Context, prayerName: String) {
    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val channelId = "prayer_alarms"
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId, "নামাজের অ্যালার্ম", NotificationManager.IMPORTANCE_HIGH
        ).apply {
            setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), null)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 400, 200, 400)
        }
        nm.createNotificationChannel(channel)
    }
    val openIntent = PendingIntent.getActivity(
        context, 0,
        Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle("নামাজের সময় হয়েছে")
        .setContentText("${genitive(prayerName)} ওয়াক্ত শুরু হয়েছে")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_ALARM)
        .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
        .setVibrate(longArrayOf(0, 400, 200, 400))
        .setContentIntent(openIntent)
        .setAutoCancel(true)
        .build()
    nm.notify(prayerName.hashCode(), notification)
}
