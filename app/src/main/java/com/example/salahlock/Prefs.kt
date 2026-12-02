package com.example.salahlock

import android.content.Context

object Prefs {
    private fun p(c: Context) = c.getSharedPreferences("salahlock", Context.MODE_PRIVATE)

    // Defaults: Karachi
    fun lat(c: Context): Double = p(c).getString("lat", "24.8607")!!.toDouble()
    fun lng(c: Context): Double = p(c).getString("lng", "67.0011")!!.toDouble()
    fun setLocation(c: Context, lat: Double, lng: Double) {
        p(c).edit().putString("lat", lat.toString()).putString("lng", lng.toString()).apply()
    }

    fun enabled(c: Context) = p(c).getBoolean("enabled", false)
    fun setEnabled(c: Context, v: Boolean) = p(c).edit().putBoolean("enabled", v).apply()

    fun setLock(c: Context, name: String, untilMillis: Long) {
        p(c).edit().putString("lockName", name).putLong("lockUntil", untilMillis).apply()
    }
    fun lockName(c: Context): String = p(c).getString("lockName", "Prayer")!!
    fun lockUntil(c: Context): Long = p(c).getLong("lockUntil", 0L)
    fun isLocked(c: Context) = System.currentTimeMillis() < lockUntil(c)
    fun clearLock(c: Context) = p(c).edit().putLong("lockUntil", 0L).apply()
}
