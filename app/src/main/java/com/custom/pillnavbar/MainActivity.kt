package com.custom.pillnavbar

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sb = StringBuilder()
        val prefs = getSharedPreferences("pill_debug", MODE_PRIVATE)
        sb.append("Saved log:\n")
        sb.append(prefs.getString("last_error", "none"))
        sb.append("\n\nOS Exit Reasons:\n")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                val reasons = am.getHistoricalProcessExitReasons(packageName, 0, 5)
                if (reasons.isEmpty()) {
                    sb.append("No recorded exits yet.")
                } else {
                    for (r in reasons) {
                        sb.append("reason=${r.reason} status=${r.status} desc=${r.description}\n")
                        val trace = r.traceInputStream?.bufferedReader()?.use { it.readText() }
                        if (!trace.isNullOrBlank()) {
                            sb.append(trace.take(1500))
                            sb.append("\n")
                        }
                        sb.append("---\n")
                    }
                }
            } catch (t: Throwable) {
                sb.append("Failed to read exit reasons: ${t.message}")
            }
        }

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setBackgroundColor(Color.BLACK)
        layout.setPadding(40, 180, 40, 60)

        val title = TextView(this)
        title.text = "Pill Nav Bar Diagnostics"
        title.textSize = 20f
        title.setTextColor(Color.parseColor("#76FF03"))
        layout.addView(title)

        val btn = Button(this)
        btn.text = "Open Accessibility Settings"
        btn.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        layout.addView(btn)

        val logView = TextView(this)
        logView.text = sb.toString()
        logView.textSize = 12f
        logView.setTextColor(Color.WHITE)
        logView.setTextIsSelectable(true)
        layout.addView(logView)

        val scroll = ScrollView(this)
        scroll.addView(layout)
        setContentView(scroll)
    }
}
