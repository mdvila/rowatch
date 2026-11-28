package dev.rowatch.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.mutableStateOf
import dagger.hilt.android.AndroidEntryPoint
import dev.rowatch.app.core.ui.theme.RoWatchTheme
import dev.rowatch.app.navigation.RoWatchRoot

// AppCompatActivity (not ComponentActivity) so per-app language selection works below Android 13.
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    // singleTop means a notification tap on an already-open app arrives here instead of
    // stacking a second activity; forward it so the NavController can follow the deep link.
    private val deepLinkIntent = mutableStateOf<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoWatchTheme {
                RoWatchRoot(
                    deepLinkIntent = deepLinkIntent.value,
                    onDeepLinkHandled = { deepLinkIntent.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLinkIntent.value = intent
    }
}
