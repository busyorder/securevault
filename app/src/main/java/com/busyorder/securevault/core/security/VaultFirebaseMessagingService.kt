package com.busyorder.securevault.core.security

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.busyorder.securevault.R
import com.busyorder.securevault.presentation.vault.VaultActivity
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import java.util.*

class VaultFirebaseMessagingService : FirebaseMessagingService() {

    private val CHANNEL_ID = "securevault_alerts"

    override fun onNewToken(token: String) {
        super.onNewToken(token)

        // Store token in Firebase under device node
        FirebaseDatabase.getInstance()
            .getReference("devices")
            .child(token)
            .setValue(true)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {

        Log.d("FCM_TEST", "Message received")

        var title = "SecureVault Alert"
        var body = "Unauthorized attempt detected"

        if (remoteMessage.data.isNotEmpty()) {
            title = remoteMessage.data["title"] ?: title
            body = remoteMessage.data["body"] ?: body
        }

        showNotification(title, body)
    }

    // ============================================
    // 🔔 LOCAL HIGH PRIORITY NOTIFICATION
    // ============================================

    private fun showNotification(title: String, message: String) {

        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // 1️⃣ Create notification channel (Android 8+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Security Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Intrusion detection alerts"
                enableLights(true)
                enableVibration(true)
            }

            notificationManager.createNotificationChannel(channel)
        }

        // 2️⃣ Intent when user taps notification
        val intent = Intent(this, VaultActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 3️⃣ Build notification
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_lock) // MUST exist
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()

        // 4️⃣ Show notification
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }

    // ============================================
    // 🚨 LOG INTRUSION EVENT TO FIREBASE
    // ============================================

    private fun logIntrusionEvent(reason: String) {

        val intrusionData = mapOf(
            "timestamp" to System.currentTimeMillis(),
            "reason" to reason,
            "device" to android.os.Build.MODEL
        )

        FirebaseDatabase.getInstance()
            .getReference("intrusion_alerts")
            .push()
            .setValue(intrusionData)

        // 🔥 ESP32 will listen to this path:
        // /intrusion_alerts/
    }
}