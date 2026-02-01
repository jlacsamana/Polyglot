package com.polyglot.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.polyglot.GlobalConstants
import com.polyglot.R

class PolyglotOverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private lateinit var overlays: MutableList<View>

    companion object {
        const val ACTION_RESHOW_NOTIFICATION = "com.polyglot.services.ACTION_RESHOW_NOTIFICATION"
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        overlays = mutableListOf()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_RESHOW_NOTIFICATION) {
            showNotification() // Call a method to build and show the notification
        } else {
            // Initial startup logic
            createNotificationChannel()
            showNotification()
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.OPAQUE
        )

        try {
            windowManager.addView(LayoutInflater.from(this).inflate(R.layout.overlay, null), params)
        } catch (e: Exception) {
            e.printStackTrace()
        }


        return START_STICKY;

    }

    override fun onDestroy() {
        super.onDestroy()
        // TODO: Clean up resources here if needed
    }

    private fun createNotificationChannel() {
        val serviceChannel = NotificationChannel(
            GlobalConstants.CHANNEL_ID,
            "Polyglot Background Service Channel",
            NotificationManager.IMPORTANCE_HIGH
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(serviceChannel)
    }


    private fun showNotification() {
        val deleteIntent = Intent(this, PolyglotOverlayService::class.java).apply {
            action = ACTION_RESHOW_NOTIFICATION
        }
        val pendingDeleteIntent = PendingIntent.getService(
            this,
            3, // Unique request code
            deleteIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(this, GlobalConstants.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Polyglot")
            .setContentText("Realtime translation service running")
            .setOngoing(false) // Must be dismissable
            .setDeleteIntent(pendingDeleteIntent)
            .build()
        startForeground(GlobalConstants.NOTIFICATION_ID, notification)
    }

}


