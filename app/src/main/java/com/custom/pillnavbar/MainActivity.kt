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
        try {
            val prefs = getSharedPreferences("pill_debug", Context.MODE_PRIVATE)
            sb.append("Saved log:\n")
            sb.append(prefs.getString("last_error", "none"))
            sb.append("\n\nExit Reasons:\n")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
                val list = am.getHistoricalProcessExitReasons(packageName, 0, 5)
                for (item in list) {
                    sb.append("reason=").append(item.reason)
                        .append(" status=").append(item.status)
                        .append(" desc=").append(item.description)
                        .append("\n")
                }
            }
        } catch (t: Throwable) {
            sb.append("Caught: ").append(t.javaClass.name).append(": ").append(t.message)
        }

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setBackgroundColor(Color.BLACK)
        layout.setPadding(40, 180, 40, 60)

        val title = TextView(this)
        title.text = "Pill Nav Bar Safe Mode"
        title.textSize = 20f
        title.setTextColor(Color.GREEN)
        layout.addView(title)

        val btn = Button(this)
        btn.text = "Open Accessibility Settings"
        btn.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        layout.addView(btn)

        val logView = TextView(this)
        logView.text = sb.toString()
        logView.textSize = 13f
        logView.setTextColor(Color.WHITE)
        logView.setTextIsSelectable(true)
        layout.addView(logView)

        val scroll = ScrollView(this)
        scroll.addView(layout)
        setContentView(scroll)
    }
}
