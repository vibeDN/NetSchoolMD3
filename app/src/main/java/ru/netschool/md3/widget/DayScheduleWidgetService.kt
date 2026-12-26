package ru.netschool.md3.widget

import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import kotlinx.coroutines.runBlocking
import ru.netschool.md3.R
import ru.netschool.md3.data.AppLogger
import ru.netschool.md3.data.AuthStore
import ru.netschool.md3.data.api.NetSchoolApi
import ru.netschool.md3.data.model.ClassMeeting
import ru.netschool.md3.data.model.CustomScheduleConfig
import ru.netschool.md3.data.model.ScheduleMerger
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DayScheduleWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory =
        DayScheduleFactory(applicationContext)
}

private class DayScheduleFactory(private val context: Context) : RemoteViewsService.RemoteViewsFactory {

    private var items: List<ClassMeeting> = emptyList()
    private var compactMode: Boolean = false
    private var nowHhMm: String = ""

    override fun onCreate() {}

    override fun onDataSetChanged() {
        runBlocking {
            val authStore = AuthStore(context)
            val session = authStore.current()
            val api = NetSchoolApi(context, authStore)

            val cal = Calendar.getInstance()
            val apiFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val dateStr = apiFmt.format(cal.time)
            nowHhMm = SimpleDateFormat("HH:mm", Locale.US).format(cal.time)

            val lessons = if (!session.isAuthorized || session.studentId == 0L) {
                if (session.useCustomSchedule) {
                    val cfg = CustomScheduleConfig.fromJson(session.customScheduleJson)
                        .getOrDefault(CustomScheduleConfig())
                    ScheduleMerger.mergeForDay(cfg, cal, emptyList(), emptyList())
                } else emptyList()
            } else {
                val apiLessons = api.getClassmeetings(session.studentId, dateStr, dateStr)
                    .getOrDefault(emptyList())
                if (session.useCustomSchedule) {
                    val cfg = CustomScheduleConfig.fromJson(session.customScheduleJson)
                        .getOrDefault(CustomScheduleConfig())
                    ScheduleMerger.mergeForDay(cfg, cal, apiLessons, emptyList())
                } else {
                    apiLessons.filter { !it.isNoLessonSlot }
                        .sortedWith(compareBy({ it.effectiveLessonNumber ?: Int.MAX_VALUE }, { it.startTime ?: "" }))
                }
            }

            compactMode = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
                .getBoolean("compact_mode", false)

            items = if (compactMode) {
                lessons.filter { lesson ->
                    val end = lesson.endTimeFormatted
                    end == null || end > nowHhMm
                }.take(2)
            } else {
                lessons
            }
            AppLogger.log(context, "WIDGET_SVC", "onDataSetChanged date=$dateStr time=$nowHhMm compact=$compactMode total=${lessons.size} shown=${items.size}")
        }
    }

    override fun onDestroy() {
        items = emptyList()
    }

    override fun getCount(): Int = items.size

    override fun getViewAt(position: Int): RemoteViews {
        val lesson = items.getOrNull(position) ?: return RemoteViews(context.packageName, R.layout.widget_day_schedule_item)
        val row = RemoteViews(context.packageName, R.layout.widget_day_schedule_item)
        val time = listOfNotNull(lesson.startTimeFormatted, lesson.endTimeFormatted)
            .takeIf { it.isNotEmpty() }
            ?.joinToString("–")
            ?: "—"
        val isNow = compactMode && position == 0 &&
            lesson.startTimeFormatted != null &&
            lesson.endTimeFormatted != null &&
            nowHhMm >= lesson.startTimeFormatted!! &&
            nowHhMm <= lesson.endTimeFormatted!!
        val subj = buildString {
            if (isNow) append("▶ ")
            lesson.effectiveLessonNumber?.let { append("$it. ") }
            append(lesson.title)
        }
        row.setTextViewText(R.id.item_time, time)
        row.setTextViewText(R.id.item_subject, subj)
        val room = lesson.effectiveRoom?.trim().orEmpty()
        row.setTextViewText(R.id.item_room, room)
        row.setViewVisibility(R.id.item_room, if (room.isBlank()) View.GONE else View.VISIBLE)
        row.setOnClickFillInIntent(R.id.widget_item_root, Intent())
        return row
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long = position.toLong()
    override fun hasStableIds(): Boolean = true
}
