package com.storyping

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val username = findViewById<EditText>(R.id.username)
        val save = findViewById<Button>(R.id.save)
        val access = findViewById<Button>(R.id.access)
        val test = findViewById<Button>(R.id.test)
        val status = findViewById<TextView>(R.id.status)

        val prefs = getSharedPreferences("storyping", MODE_PRIVATE)
        username.setText(prefs.getString("username", ""))

        if (Build.VERSION.SDK_INT >= 33)
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 10)

        save.setOnClickListener {
            val u = username.text.toString().trim().removePrefix("@").lowercase()
            if (u.isBlank()) { username.error = "Enter a username"; return@setOnClickListener }
            prefs.edit().putString("username", u).apply()
            status.text = "Watching Instagram stories for @$u"
            Toast.makeText(this, "Saved @$u", Toast.LENGTH_SHORT).show()
        }

        access.setOnClickListener {
            startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
        }

        test.setOnClickListener {
            StoryNotificationListener.sendTest(this)
        }
    }
}
