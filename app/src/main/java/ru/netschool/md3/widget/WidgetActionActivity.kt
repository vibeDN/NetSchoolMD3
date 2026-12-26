package ru.netschool.md3.widget

import android.app.Activity
import android.os.Bundle

class WidgetActionActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        when (intent?.action) {
            DayScheduleWidgetProvider.ACTION_TOGGLE_MODE -> DayScheduleWidgetProvider.toggleMode(applicationContext)
            DayScheduleWidgetProvider.ACTION_REFRESH -> DayScheduleWidgetProvider.updateAll(applicationContext)
        }
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }
}
