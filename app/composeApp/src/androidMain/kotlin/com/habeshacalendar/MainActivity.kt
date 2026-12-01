package com.habeshacalendar

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.habeshacalendar.platform.buildAndroidDependencies

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }

        val openEvents = intent?.getBooleanExtra(EXTRA_OPEN_EVENTS, false) ?: false
        val deps = buildAndroidDependencies(applicationContext)

        setContent {
            HabeshaCalendarRoot(
                deps = deps,
                initialOpenEvents = openEvents
            )
        }
    }

    companion object {
        const val EXTRA_OPEN_EVENTS = "open_events"
    }
}
