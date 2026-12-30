package com.kokouliss.closetanything

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.kokouliss.closetanything.core.data.isBackendConfigured
import com.kokouliss.closetanything.core.data.log.AppLog
import com.kokouliss.closetanything.core.domain.model.Arrival
import com.kokouliss.closetanything.core.ui.theme.ClosetAnythingTheme
import dagger.hilt.android.AndroidEntryPoint

// The link in an intent comes from outside the app: a tapped invite link or a scanned label. It is
// only ever parsed into an invite code or the ids of a label, which the security rules check.
private fun Intent.arrival(): Arrival? = if (action == Intent.ACTION_VIEW) dataString?.let(Arrival::from) else null

// AppCompatActivity, because it is what applies the language chosen in Settings on Android 9 to 12.
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    /** What the tapped link asks for, until the households screen has done it. */
    private var arrival by mutableStateOf<Arrival?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Not after a rotation: by then the join has already started.
        if (savedInstanceState == null) arrival = intent.arrival()
        // Checked before any screen asks Hilt for Firebase, which would crash without a configuration.
        val isConfigured = isBackendConfigured(this)
        AppLog.i("App", "Activity created, Firebase configured: $isConfigured")
        setContent {
            ClosetAnythingTheme {
                if (isConfigured) {
                    // Null state: a fresh start, not a rotation. The loader then plays one whole loop.
                    ClosetAnythingApp(opened = savedInstanceState == null, arrival = arrival, onArrivalHandled = { arrival = null })
                } else {
                    SetupNeededScreen()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        arrival = intent.arrival()
    }
}
