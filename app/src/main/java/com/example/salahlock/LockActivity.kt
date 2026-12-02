package com.example.salahlock

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class LockActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private val expiryCheck = object : Runnable {
        override fun run() {
            if (!Prefs.isLocked(this@LockActivity)) release()
            else handler.postDelayed(this, 5000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        if (!Prefs.isLocked(this)) {
            finish()
            return
        }

        val pad = (24 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            setPadding(pad, pad, pad, pad)
        }
        root.addView(TextView(this).apply {
            text = "Time for ${Prefs.lockName(this@LockActivity)}"
            textSize = 30f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        })
        root.addView(TextView(this).apply {
            text = "Go pray. Then come back and type:\nWallahi I prayed"
            textSize = 18f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, pad, 0, pad)
        })
        val input = EditText(this).apply {
            hint = "Wallahi I prayed"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            inputType = InputType.TYPE_CLASS_TEXT
            setSingleLine(true)
        }
        root.addView(input)
        root.addView(Button(this).apply {
            text = "Unlock"
            setOnClickListener {
                if (normalize(input.text.toString()) == "wallahi i prayed") {
                    Prefs.clearLock(this@LockActivity)
                    release()
                } else {
                    Toast.makeText(
                        this@LockActivity, "Type exactly: Wallahi I prayed", Toast.LENGTH_SHORT
                    ).show()
                }
            }
        })
        setContentView(root)
    }

    private fun normalize(s: String) =
        s.lowercase().replace(Regex("[^a-z ]"), "").trim().replace(Regex("\\s+"), " ")

    private fun release() {
        try { stopLockTask() } catch (_: Exception) {}
        finish()
    }

    override fun onResume() {
        super.onResume()
        if (Prefs.isLocked(this)) {
            // Screen pinning: blocks Home/Recents until unlocked (needs "App pinning" enabled in Settings).
            try { startLockTask() } catch (_: Exception) {}
            handler.post(expiryCheck)
        }
    }

    override fun onPause() {
        handler.removeCallbacks(expiryCheck)
        super.onPause()
    }

    @Deprecated("Back is disabled while locked")
    override fun onBackPressed() {
        if (!Prefs.isLocked(this)) super.onBackPressed()
    }
}
