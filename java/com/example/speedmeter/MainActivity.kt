package com.example.speedmeter

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.content.ContextCompat

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Thread.setDefaultUncaughtExceptionHandler { _, e ->
            runOnUiThread {
                showErrorScreen(e.stackTraceToString())
            }
        }

        try {
            setContentView(R.layout.activity_main)

            val statusText = findViewById<TextView>(R.id.statusText)

            findViewById<Button>(R.id.btnStart).setOnClickListener {
                try {
                    val intent = Intent(this, SpeedService::class.java)
                    ContextCompat.startForegroundService(this, intent)
                    statusText.text = "Running in status bar notification"
                } catch (e: Exception) {
                    statusText.text = "Start Error:\n${e.message}"
                }
            }

            findViewById<Button>(R.id.btnStop).setOnClickListener {
                try {
                    stopService(Intent(this, SpeedService::class.java))
                    statusText.text = "Stopped"
                } catch (e: Exception) {
                    statusText.text = "Stop Error:\n${e.message}"
                }
            }
        } catch (e: Throwable) {
            showErrorScreen(e.stackTraceToString())
        }
    }

    private fun showErrorScreen(message: String) {
        val scroll = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }
        val tv = TextView(this).apply {
            text = "CRASH LOG:\n\n$message"
            textSize = 12f
            setTextIsSelectable(true)
        }
        layout.addView(tv)
        scroll.addView(layout)
        setContentView(scroll)
    }
}
