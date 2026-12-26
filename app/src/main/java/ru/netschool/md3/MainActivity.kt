package ru.netschool.md3

import android.os.Build
import android.os.Bundle
import android.view.Display
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ru.netschool.md3.data.AuthStore
import ru.netschool.md3.data.SessionState
import ru.netschool.md3.data.api.NetSchoolApi
import ru.netschool.md3.data.model.RegionEndpoint
import ru.netschool.md3.ui.screens.auth.AuthWebViewScreen
import ru.netschool.md3.ui.screens.auth.RegionSelectScreen
import ru.netschool.md3.ui.screens.main.MainScaffold
import ru.netschool.md3.ui.theme.NetSchoolTheme

class MainActivity : ComponentActivity() {
    override fun onResume() {
        super.onResume()
        ru.netschool.md3.data.AppLogger.log(applicationContext, "APP", "MainActivity.onResume")
        ru.netschool.md3.widget.DayScheduleWidgetProvider.updateAll(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ru.netschool.md3.data.AppLogger.installCrashHandler(applicationContext)
        ru.netschool.md3.data.AppLogger.log(applicationContext, "APP", "MainActivity.onCreate")
        enableHighRefreshRate()
        enableEdgeToEdge()

        val authStore = AuthStore(applicationContext)
        val api = NetSchoolApi(applicationContext, authStore)
        ru.netschool.md3.widget.DayScheduleWidgetProvider.updateAll(applicationContext)

        setContent {
            val session by authStore.sessionFlow.collectAsState(initial = SessionState())
            var selectedEndpoint by remember { mutableStateOf<RegionEndpoint?>(null) }

            NetSchoolTheme(
                themeMode = session.themeMode,
                dynamicColor = session.dynamicColor
            ) {
                when {
                    session.isAuthorized -> {
                        MainScaffold(
                            session = session,
                            api = api,
                            authStore = authStore,
                            onLoggedOut = { selectedEndpoint = null }
                        )
                    }
                    selectedEndpoint != null -> {
                        AuthWebViewScreen(
                            endpoint = selectedEndpoint!!,
                            api = api,
                            authStore = authStore,
                            onBack = { selectedEndpoint = null },
                            onAuthSuccess = { selectedEndpoint = null }
                        )
                    }
                    else -> {
                        RegionSelectScreen(
                            api = api,
                            onRegionSelected = { selectedEndpoint = it }
                        )
                    }
                }
            }
        }
    }

    private fun enableHighRefreshRate() {
        runCatching {
            val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            } ?: return
            val currentMode = display.mode
            val bestMode = display.supportedModes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
                ?: display.supportedModes.maxByOrNull { it.refreshRate }
            if (bestMode != null && bestMode.refreshRate > currentMode.refreshRate) {
                window.attributes = window.attributes.apply {
                    preferredDisplayModeId = bestMode.modeId
                }
            }
        }
    }
}
