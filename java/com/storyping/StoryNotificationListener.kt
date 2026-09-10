package com.storyping

import android.app.*
import android.content.Context
import android.content.Intent
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import java.util.Locale

class StoryNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.instagram.android") return

        val prefs = getSharedPreferences("storyping", MODE_PRIVATE)
        val username = prefs.getString("username", "")?.trim()?.lowercase(Locale.ROOT) ?: return
        if (username.isBlank()) return

        val extras = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString()?.lowercase(Locale.ROOT) ?: ""
        val text = extras.getCharSequence("android.text")?.toString()?.lowercase(Locale.ROOT) ?: ""
        val big = extras.getCharSequence("android.bigText")?.toString()?.lowercase(Locale.ROOT) ?: ""
        val combined = "$title $text $big"

        val userMatch = combined.contains("@$username") || combined.contains(username)
        val storyWords = listOf("story", "stories", "story added", "added to their story")
        val storyMatch = storyWords.any { combined.contains(it) }

        if (userMatch && storyMatch) notifyUser(username)
    }

    private fun notifyUser(username: String) {
        val channelId = "story_alerts"
        val nm = getSystemService(NotificationManager::class.java)
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel(channelId, "Story alerts",
                    NotificationManager.IMPORTANCE_HIGH)
            )
        }

        val open = packageManager.getLaunchIntentForPackage("com.instagram.android")
        val pi = PendingIntent.getActivity(
            this, 0, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val n = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Instagram story alert")
            .setContentText("@$username posted a story")
            .setAutoCancel(true)
            .setContentIntent(pi)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        nm.notify(username.hashCode(), n)
    }

    companion object {
        fun sendTest(context: Context) {
            val prefs = context.getSharedPreferences("storyping", Context.MODE_PRIVATE)
            val u = prefs.getString("username", "") ?: "friend"
            val nm = context.getSystemService(NotificationManager::class.java)
            val channelId = "story_alerts"
            if (android.os.Build.VERSION.SDK_INT >= 26)
                nm.createNotificationChannel(NotificationChannel(channelId, "Story alerts", NotificationManager.IMPORTANCE_HIGH))
            nm.notify(999, NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("StoryPing test")
                .setContentText("@$u story alert works")
                .setAutoCancel(true).build())
        }
    }
}
