package com.example.salahlock

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.util.Calendar
import java.util.Date

data class Slot(val name: String, val time: Date)

object PrayerScheduler {
    /** The lock never lasts longer than this, so you can't get stuck forever. */
    const val LOCK_CAP_MS = 90L * 60 * 1000

    fun slotsFor(c: Context, dayOffset: Int): List<Slot> {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
        val dc = DateComponents(
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)
        )
        val params = CalculationMethod.KARACHI.parameters
        params.madhab = Madhab.HANAFI
        val pt = PrayerTimes(Coordinates(Prefs.lat(c), Prefs.lng(c)), dc, params)
        return listOf(
            Slot("Fajr", pt.fajr),
            Slot("Dhuhr", pt.dhuhr),
            Slot("Asr", pt.asr),
            Slot("Maghrib", pt.maghrib),
            Slot("Isha", pt.isha)
        )
    }

    fun upcoming(c: Context, afterMillis: Long): Slot? =
        (slotsFor(c, 0) + slotsFor(c, 1)).firstOrNull { it.time.time > afterMillis }

    private fun pending(c: Context, name: String): PendingIntent =
        PendingIntent.getBroadcast(
            c, 0,
            Intent(c, AlarmReceiver::class.java).putExtra("name", name),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    /** Schedules one alarm for the first prayer after [afterMillis]. */
    fun scheduleNext(c: Context, afterMillis: Long = System.currentTimeMillis()) {
        val am = c.getSystemService(AlarmManager::class.java)
        if (!Prefs.enabled(c)) {
            am.cancel(pending(c, ""))
            return
        }
        val next = upcoming(c, afterMillis) ?: return
        val pi = pending(c, next.name)
        val t = next.time.time
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pi)
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pi)
        }
    }
}
