package com.axilane.auto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.axilane.auto.core.ReceiverController
import com.axilane.auto.core.ProjectionProtocol
import com.axilane.auto.core.ConnectionKind
import com.axilane.auto.ui.screen.HomeScreen
import com.axilane.auto.ui.screen.SettingsScreen
import com.axilane.auto.ui.screen.SplashScreen
import com.axilane.auto.ui.theme.AxilaneAutoTheme
import com.axilane.auto.ui.theme.Axilane
import androidx.compose.foundation.layout.safeDrawingPadding
import com.axilane.auto.ui.theme.AxilaneMotion

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val controller = ReceiverController()
        val preferences = getSharedPreferences("axilane_connection", MODE_PRIVATE)
        val savedProtocol = ProjectionProtocol.entries.firstOrNull { it.name == preferences.getString("protocol", null) } ?: ProjectionProtocol.CarPlay
        val savedTransport = ConnectionKind.entries.firstOrNull { it.name == preferences.getString("transport", null) }
        controller.configure(savedProtocol, savedTransport)
        setContent {
            // The splash only covers a cold start; a saved instance means the activity
            // was recreated (rotation, process restore) and must not replay it.
            var splashDone by rememberSaveable { mutableStateOf(savedInstanceState != null) }
            var darkTheme by rememberSaveable { mutableStateOf(true) }
            var showSettings by rememberSaveable { mutableStateOf(false) }
            val snapshot by controller.state.collectAsState()

            AxilaneAutoTheme(darkTheme = darkTheme) {
                Box(
                    Modifier
                        .fillMaxSize()
                         .background(Axilane.palette.canvas)
                        .safeDrawingPadding(),
                ) {
                    Crossfade(
                        targetState = showSettings,
                        animationSpec = tween(AxilaneMotion.standard),
                        label = "screen",
                    ) { settings ->
                        if (settings) {
                            SettingsScreen(
                                darkTheme = darkTheme,
                                onToggleTheme = { darkTheme = it },
                                onBack = { showSettings = false },
                                version = BuildConfig.VERSION_NAME,
                                protocol = snapshot.protocol,
                                transport = snapshot.active,
                                onSaveConnection = { protocol, transport ->
                                    preferences.edit().putString("protocol", protocol.name).putString("transport", transport?.name).apply()
                                    controller.configure(protocol, transport)
                                },
                            )
                        } else {
                            HomeScreen(
                                snapshot = snapshot,
                                onSelect = controller::select,
                                onOpenSettings = { showSettings = true },
                            )
                        }
                    }
                    if (!splashDone) {
                        SplashScreen(onFinished = { splashDone = true })
                    }
                }
            }
        }
    }
}
