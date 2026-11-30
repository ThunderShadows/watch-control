package com.watchcoach.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.watchcoach.app.ui.WatchCoachApp
import com.watchcoach.app.ui.theme.WatchCoachTheme

class MainActivity : ComponentActivity() {
    private var openRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        openRoute = intent?.getStringExtra(EXTRA_OPEN)
        enableEdgeToEdge()
        setContent {
            WatchCoachTheme {
                WatchCoachApp(
                    openRoute = openRoute,
                    onRouteConsumed = { openRoute = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openRoute = intent.getStringExtra(EXTRA_OPEN)
    }

    companion object {
        const val EXTRA_OPEN = "open"
    }
}
