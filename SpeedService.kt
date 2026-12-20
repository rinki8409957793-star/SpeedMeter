package com.example.speedmeter

import android.app.*
import android.content.Intent
import android.net.TrafficStats
import android.os.*
import androidx.core.app.NotificationCompat

class SpeedService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private var lastRxBytes = 0L
    private var lastTxBytes = 0L
    private val channelId = "speed_meter_channel"
    private val notifId = 101

    private val runnable = object : Runnable {
        override fun run() {
            val rxNow = TrafficStats.getTotalRxBytes()
            val txNow = TrafficStats.getTotalTxBytes()

            val downSpeed = (rxNow - lastRxBytes).coerceAtLeast(0L)
            val upSpeed = (txNow - lastTxBytes).coerceAtLeast(0L)

            lastRxBytes = rxNow
            lastTxBytes = txNow

            val text = "↓ ${formatSpeed(downSpeed)}   ↑ ${formatSpeed(upSpeed)}"
            updateNotification(text)

            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createChannel()
        lastRxBytes = TrafficStats.getTotalRxBytes()
        lastTxBytes = TrafficStats.getTotalTxBytes()
        startForeground(notifId, buildNotification("Starting speed meter..."))
        handler.post(runnable)
    }

    override fun onDestroy() {
        handler.removeCallbacks(runnable)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun formatSpeed(bytesPerSec: Long): String {
        val kb = bytesPerSec / 1024.0
        return if (kb >= 1024.0) {
            String.format("%.1f MB/s", kb / 1024.0)
        } else {
            String.format("%.0f KB/s", kb)
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Internet Speed Meter",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(text: String): Notification {
        return NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("Live Internet Speed")
            .setContentText(text)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    private fun updateNotification(text: String) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(notifId, buildNotification(text))
    }
}
