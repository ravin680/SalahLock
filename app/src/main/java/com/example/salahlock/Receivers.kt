package com.example.salahlock

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

object LockLauncher {
    fun show(c: Context) {
        val i = Intent(c, LockActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)

        // Full-screen notification: works even where background starts are blocked.
        val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel("lock", "Prayer lock", NotificationManager.IMPORTANCE_HIGH)
        )
        val pi = PendingIntent.getActivity(
            c, 1, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val n = Notification.Builder(c, "lock")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle("Time to pray")
            .setContentText("Tap to open")
            .setCategory(Notification.CATEGORY_ALARM)
            .setFullScreenIntent(pi, true)
            .setAutoCancel(true)
            .build()
        try { nm.notify(1, n) } catch (_: SecurityException) {}

        // Direct launch (allowed when the "display over other apps" permission is granted).
        if (Settings.canDrawOverlays(c)) {
            try { c.startActivity(i) } catch (_: Exception) {}
        }
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (!Prefs.enabled(context)) return
        val name = intent.getStringExtra("name") ?: "Prayer"
        val now = System.currentTimeMillis()
        val nextPrayer = PrayerScheduler.upcoming(context, now + 60_000)
        val end = minOf(now + PrayerScheduler.LOCK_CAP_MS, nextPrayer?.time?.time ?: Long.MAX_VALUE)
        Prefs.setLock(context, name, end)
        LockLauncher.show(context)
        PrayerScheduler.scheduleNext(context, now + 60_000)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (!Prefs.enabled(context)) return
        PrayerScheduler.scheduleNext(context)
        if (Prefs.isLocked(context)) LockLauncher.show(context)
    }
}
