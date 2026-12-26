package ru.netschool.md3.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import ru.netschool.md3.MainActivity
import ru.netschool.md3.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DayScheduleWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgets(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED -> updateAll(context)
            ACTION_TOGGLE_MODE -> toggleMode(context)
        }
    }

    companion object {
        const val ACTION_REFRESH = "ru.netschool.md3.widget.ACTION_REFRESH"
        const val ACTION_TOGGLE_MODE = "ru.netschool.md3.widget.ACTION_TOGGLE_MODE"
        private const val PREFS_NAME = "widget_prefs"
        private const val KEY_COMPACT_MODE = "compact_mode"

        fun toggleMode(context: Context) {
            val appCtx = context.applicationContext
            val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val current = prefs.getBoolean(KEY_COMPACT_MODE, false)
            prefs.edit().putBoolean(KEY_COMPACT_MODE, !current).commit()
            updateAll(appCtx)
        }

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, DayScheduleWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                updateWidgets(context, manager, ids)
            }
        }

        private fun updateWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val appCtx = context.applicationContext
            val cal = Calendar.getInstance()
            val titleFmt = SimpleDateFormat("EEE, d MMM", Locale("ru"))
            val titleText = titleFmt.format(cal.time).replaceFirstChar { it.uppercase() }
            val compactMode = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_COMPACT_MODE, false)

            for (widgetId in appWidgetIds) {
                val views = RemoteViews(appCtx.packageName, R.layout.widget_day_schedule)
                views.setTextViewText(R.id.widget_title, titleText)
                views.setTextViewText(R.id.widget_mode_btn, if (compactMode) "Весь день" else "Сейчас")
                views.setTextViewText(
                    R.id.widget_empty,
                    if (compactMode) "Уроки на сегодня закончились" else "На сегодня уроков нет"
                )
                views.setEmptyView(R.id.widget_lessons_list, R.id.widget_empty)

                val serviceIntent = Intent(appCtx, DayScheduleWidgetService::class.java).apply {
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME))
                }
                @Suppress("DEPRECATION")
                views.setRemoteAdapter(R.id.widget_lessons_list, serviceIntent)

                val openAppIntent = PendingIntent.getActivity(
                    appCtx,
                    0,
                    Intent(appCtx, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_title, openAppIntent)
                views.setOnClickPendingIntent(R.id.widget_empty, openAppIntent)
                views.setPendingIntentTemplate(R.id.widget_lessons_list, openAppIntent)

                val toggleIntent = PendingIntent.getActivity(
                    appCtx,
                    widgetId * 10 + 2,
                    Intent(appCtx, WidgetActionActivity::class.java).apply {
                        action = ACTION_TOGGLE_MODE
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_mode_btn, toggleIntent)

                val refreshIntent = PendingIntent.getActivity(
                    appCtx,
                    widgetId * 10 + 1,
                    Intent(appCtx, WidgetActionActivity::class.java).apply {
                        action = ACTION_REFRESH
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_refresh, refreshIntent)

                appWidgetManager.updateAppWidget(widgetId, views)
                @Suppress("DEPRECATION")
                appWidgetManager.notifyAppWidgetViewDataChanged(widgetId, R.id.widget_lessons_list)
            }
        }
    }
}
