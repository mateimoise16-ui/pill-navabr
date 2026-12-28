package com.custom.pillnavbar

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("pill_debug", MODE_PRIVATE)
        val lastError = prefs.getString("last_error", "No crash recorded yet.")

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setBackgroundColor(Color.BLACK)
        layout.setPadding(40, 80, 40, 40)

        val title = TextView(this)
        title.text = "Pill Nav Bar v1.2"
        title.textSize = 22f
        title.setTextColor(Color.parseColor("#76FF03"))
        layout.addView(title)

        val btn = Button(this)
        btn.text = "Open Accessibility Settings"
        btn.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        layout.addView(btn)

        val logView = TextView(this)
        logView.text = lastError
        logView.textSize = 12f
        logView.setTextColor(Color.WHITE)
        logView.setTextIsSelectable(true)
        layout.addView(logView)

        val scroll = ScrollView(this)
        scroll.addView(layout)
        setContentView(scroll)
    }
}
