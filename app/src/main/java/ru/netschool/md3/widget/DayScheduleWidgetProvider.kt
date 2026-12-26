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
import ru.netschool.md3.data.AppLogger
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DayScheduleWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        AppLogger.log(context, "WIDGET", "onUpdate ids=${appWidgetIds.joinToString()}")
        updateWidgets(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        AppLogger.log(context, "WIDGET", "onReceive action=${intent.action} data=${intent.data}")
        if (intent.data?.scheme == "netschool") {
            when (intent.data?.host) {
                "toggle" -> {
                    toggleMode(context)
                    return
                }
                "refresh" -> {
                    updateAll(context)
                    return
                }
            }
        }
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
            val next = !current
            prefs.edit().putBoolean(KEY_COMPACT_MODE, next).commit()
            AppLogger.log(appCtx, "WIDGET", "toggleMode $current -> $next")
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
            AppLogger.log(appCtx, "WIDGET", "updateWidgets ids=${appWidgetIds.joinToString()} title='$titleText' compact=$compactMode")

            for (widgetId in appWidgetIds) {
                val views = RemoteViews(appCtx.packageName, R.layout.widget_day_schedule)
                views.setTextViewText(R.id.widget_title, titleText)
                views.setTextViewText(R.id.widget_mode_btn, if (compactMode) "Сейчас" else "Весь день")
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

                val toggleIntent = PendingIntent.getBroadcast(
                    appCtx,
                    widgetId * 10 + 2,
                    Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).apply {
                        component = ComponentName(appCtx, DayScheduleWidgetProvider::class.java)
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf(widgetId))
                        data = Uri.parse("netschool://toggle/$widgetId")
                        addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_mode_btn, toggleIntent)

                val refreshIntent = PendingIntent.getBroadcast(
                    appCtx,
                    widgetId * 10 + 1,
                    Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).apply {
                        component = ComponentName(appCtx, DayScheduleWidgetProvider::class.java)
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf(widgetId))
                        data = Uri.parse("netschool://refresh/$widgetId")
                        addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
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
