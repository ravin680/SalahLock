package com.example.salahlock

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var times: TextView
    private lateinit var latField: EditText
    private lateinit var lngField: EditText
    private lateinit var enableSwitch: Switch

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(24), dp(16), dp(16))
        }
        fun label(s: String, size: Float = 16f) = TextView(this).apply {
            text = s; textSize = size; setPadding(0, dp(8), 0, dp(4))
        }
        fun button(s: String, onClick: () -> Unit) = Button(this).apply {
            text = s; setOnClickListener { onClick() }
        }

        root.addView(label("Salah Lock", 28f))
        enableSwitch = Switch(this).apply {
            text = "Lock phone at prayer times"
            isChecked = Prefs.enabled(this@MainActivity)
        }
        root.addView(enableSwitch)

        root.addView(label("Location (for prayer times). Default: Karachi"))
        latField = EditText(this).apply {
            hint = "Latitude"; setText(Prefs.lat(this@MainActivity).toString())
            inputType = 0x00001002 or 0x00002000 // signed decimal number
        }
        lngField = EditText(this).apply {
            hint = "Longitude"; setText(Prefs.lng(this@MainActivity).toString())
            inputType = 0x00001002 or 0x00002000
        }
        root.addView(latField)
        root.addView(lngField)
        root.addView(button("Save") { save() })

        times = label("")
        root.addView(times)

        root.addView(label("Setup (do each once)", 20f))
        root.addView(button("1. Allow display over other apps") {
            startActivity(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            )
        })
        root.addView(button("2. Allow exact alarms") {
            if (Build.VERSION.SDK_INT >= 31) {
                startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName"))
                )
            }
        })
        root.addView(button("3. Allow notifications") {
            if (Build.VERSION.SDK_INT >= 33) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
            }
        })
        root.addView(button("4. Allow full-screen alerts (Android 14+)") {
            if (Build.VERSION.SDK_INT >= 34) {
                startActivity(
                    Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:$packageName"))
                )
            }
        })
        root.addView(button("5. Open security settings (turn ON \"App pinning\")") {
            startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
        })
        root.addView(label(
            "Also set this app's battery usage to \"Unrestricted\" so alarms are never delayed."
        ))

        root.addView(button("Test lock now (2 minutes)") {
            Prefs.setLock(this, "Test", System.currentTimeMillis() + 2 * 60 * 1000)
            startActivity(Intent(this, LockActivity::class.java))
        })

        setContentView(ScrollView(this).apply {
            addView(root, ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        })
        refreshTimes()
    }

    private fun save() {
        val lat = latField.text.toString().toDoubleOrNull()
        val lng = lngField.text.toString().toDoubleOrNull()
        if (lat == null || lng == null || lat !in -90.0..90.0 || lng !in -180.0..180.0) {
            Toast.makeText(this, "Invalid latitude/longitude", Toast.LENGTH_SHORT).show()
            return
        }
        Prefs.setLocation(this, lat, lng)
        Prefs.setEnabled(this, enableSwitch.isChecked)
        PrayerScheduler.scheduleNext(this)
        refreshTimes()
        Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
    }

    private fun refreshTimes() {
        val fmt = SimpleDateFormat("h:mm a", Locale.getDefault())
        times.text = "Today:\n" + PrayerScheduler.slotsFor(this, 0)
            .joinToString("\n") { "${it.name}  ${fmt.format(it.time)}" }
    }
}
