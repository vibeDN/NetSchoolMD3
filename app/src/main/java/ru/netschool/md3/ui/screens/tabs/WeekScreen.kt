package ru.netschool.md3.ui.screens.tabs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ru.netschool.md3.data.AuthStore
import ru.netschool.md3.data.SessionState
import ru.netschool.md3.data.api.NetSchoolApi
import ru.netschool.md3.data.model.ClassMeeting
import ru.netschool.md3.data.model.CustomScheduleConfig
import ru.netschool.md3.data.model.ScheduleMerger
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun WeekScreen(
    api: NetSchoolApi,
    studentId: Long,
    session: SessionState,
    authStore: AuthStore
) {
    var editingLesson by remember { mutableStateOf<Pair<String, ClassMeeting>?>(null) }
    var editHwText by remember { mutableStateOf("") }
    val weekStart = remember {
        mutableStateOf(Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        })
    }
    var grouped by remember { mutableStateOf<Map<String, List<ClassMeeting>>>(emptyMap()) }
    var sharedHw by remember { mutableStateOf<Map<String, ru.netschool.md3.data.model.SharedHomeworkItem>>(emptyMap()) }
    val expandedDays = remember { mutableStateMapOf<String, Boolean>() }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val apiFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val headerFmt = remember { SimpleDateFormat("d MMM", Locale("ru")) }
    val dayHeaderFmt = remember { SimpleDateFormat("EEEE, d MMMM", Locale("ru")) }
    val todayKey = remember { apiFmt.format(Calendar.getInstance().time) }

    fun loadWeek() {
        if (studentId == 0L) return
        val startStr = apiFmt.format(weekStart.value.time)
        val endCal = (weekStart.value.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 6) }
        val endStr = apiFmt.format(endCal.time)
        scope.launch {
            isLoading = true
            error = null
            val assignments = api.getAssignmentsForCurrentTerm(studentId).getOrDefault(emptyList())
            if (session.syncServerUrl.isNotBlank() && session.classSyncKey.isNotBlank()) {
                api.getClassHomework(session.syncServerUrl, session.classSyncKey)
                    .onSuccess { sharedHw = it }
            }
            api.getClassmeetings(studentId, startStr, endStr)
                .onSuccess { list ->
                    grouped = if (session.useCustomSchedule) {
                        val cfg = CustomScheduleConfig.fromJson(session.customScheduleJson)
                            .getOrDefault(CustomScheduleConfig())
                        (0..5).associate { offset ->
                            val dayCal = (weekStart.value.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
                            val key = apiFmt.format(dayCal.time)
                            key to ScheduleMerger.mergeForDay(cfg, dayCal, list, assignments)
                        }.filterValues { it.isNotEmpty() }
                    } else {
                        list.filter { !it.isNoLessonSlot }
                            .map { cm ->
                                if (cm.assignments.isNotEmpty()) cm
                                else cm.copy(assignments = assignments.filter { it.classmeetingId == cm.effectiveId })
                            }
                            .sortedWith(compareBy({ it.effectiveLessonNumber ?: Int.MAX_VALUE }, { it.startTime ?: "" }))
                            .groupBy { it.effectiveDate ?: "Без даты" }
                    }
                    grouped.keys.forEach { key ->
                        if (key !in expandedDays) {
                            expandedDays[key] = (key == todayKey)
                        }
                    }
                }
                .onFailure { error = it.localizedMessage }
            isLoading = false
        }
    }

    LaunchedEffect(studentId, weekStart.value.timeInMillis, session.useCustomSchedule, session.customScheduleJson) { loadWeek() }

    val endCal = (weekStart.value.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 6) }

    Column(Modifier.fillMaxSize()) {
        Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = {
                    val next = (weekStart.value.clone() as Calendar).apply { add(Calendar.WEEK_OF_YEAR, -1) }
                    weekStart.value = next
                }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Предыдущая неделя")
                }
                Text(
                    text = "${headerFmt.format(weekStart.value.time)} – ${headerFmt.format(endCal.time)}",
                    style = MaterialTheme.typography.titleMedium
                )
                IconButton(onClick = {
                    val next = (weekStart.value.clone() as Calendar).apply { add(Calendar.WEEK_OF_YEAR, 1) }
                    weekStart.value = next
                }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Следующая неделя")
                }
            }
        }

        when {
            isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            error != null -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text(error!!, color = MaterialTheme.colorScheme.error)
            }
            grouped.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("На этой неделе уроков нет", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                grouped.toSortedMap().forEach { (date, lessons) ->
                    val isExpanded = expandedDays[date] ?: false
                    val prettyDate = runCatching {
                        val parsed = apiFmt.parse(date)
                        if (parsed != null) dayHeaderFmt.format(parsed).replaceFirstChar { it.uppercase() } else date
                    }.getOrDefault(date)

                    item(key = "day_$date") {
                        Column(Modifier.fillMaxWidth()) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedDays[date] = !isExpanded }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = prettyDate,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (date == todayKey) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${lessons.size} ур.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null
                                    )
                                }
                            }

                            AnimatedVisibility(visible = isExpanded) {
                                Column(
                                    modifier = Modifier.padding(top = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    lessons.forEach { lesson ->
                                        val key = dayHwKey(date, lesson)
                                        val customHw = session.dayHomeworkOverrides[key] ?: sharedHw[key]?.text
                                        LessonCard(
                                            lesson = lesson,
                                            customHomework = customHw,
                                            homeworkOverrides = session.homeworkOverrides,
                                            onEditHomework = {
                                                editHwText = customHw ?: lesson.assignments.firstOrNull()?.let {
                                                    session.homeworkOverrides[it.effectiveId] ?: it.title
                                                } ?: ""
                                                editingLesson = date to lesson
                                            }
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingLesson?.let { (dateStr, lesson) ->
        val key = dayHwKey(dateStr, lesson)
        AlertDialog(
            onDismissRequest = { editingLesson = null },
            title = { Text("Д/З: ${lesson.title}") },
            text = {
                OutlinedTextField(
                    value = editHwText,
                    onValueChange = { editHwText = it },
                    label = { Text("Домашнее задание") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (session.syncServerUrl.isNotBlank() && session.classSyncKey.isNotBlank()) {
                        TextButton(onClick = {
                            scope.launch {
                                val txt = editHwText.trim()
                                authStore.saveDayHomeworkOverride(key, txt.ifBlank { null })
                                api.putClassHomework(
                                    serverUrl = session.syncServerUrl,
                                    classKey = session.classSyncKey,
                                    hwKey = key,
                                    text = txt,
                                    authorName = "Класс"
                                )
                                editingLesson = null
                                loadWeek()
                            }
                        }) {
                            Text("Всему классу")
                        }
                    }
                    TextButton(onClick = {
                        scope.launch {
                            authStore.saveDayHomeworkOverride(key, editHwText.trim().ifBlank { null })
                            editingLesson = null
                        }
                    }) {
                        Text("Себе")
                    }
                }
            },
            dismissButton = {
                Row {
                    if (key in session.dayHomeworkOverrides) {
                        TextButton(onClick = {
                            scope.launch {
                                authStore.saveDayHomeworkOverride(key, null)
                                editingLesson = null
                            }
                        }) {
                            Text("Сбросить")
                        }
                    }
                    TextButton(onClick = { editingLesson = null }) {
                        Text("Отмена")
                    }
                }
            }
        )
    }
}
