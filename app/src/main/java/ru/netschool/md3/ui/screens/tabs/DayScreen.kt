package ru.netschool.md3.ui.screens.tabs

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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

fun dayHwKey(dateStr: String, lesson: ClassMeeting): String =
    "${dateStr}_${lesson.effectiveLessonNumber ?: 0}_${lesson.title}"

@Composable
fun DayScreen(
    api: NetSchoolApi,
    studentId: Long,
    session: SessionState,
    authStore: AuthStore
) {
    val cal = remember { mutableStateOf(Calendar.getInstance()) }
    var lessons by remember { mutableStateOf<List<ClassMeeting>>(emptyList()) }
    var sharedHw by remember { mutableStateOf<Map<String, ru.netschool.md3.data.model.SharedHomeworkItem>>(emptyMap()) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var editingLesson by remember { mutableStateOf<Pair<String, ClassMeeting>?>(null) }
    var editHwText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val apiFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val uiFmt = remember { SimpleDateFormat("EEEE, d MMMM", Locale("ru")) }
    val currentDateStr = apiFmt.format(cal.value.time)

    fun loadDay() {
        if (studentId == 0L) return
        val dateStr = apiFmt.format(cal.value.time)
        scope.launch {
            isLoading = true
            error = null
            val assignments = api.getAssignmentsForCurrentTerm(studentId).getOrDefault(emptyList())
            if (session.syncServerUrl.isNotBlank() && session.classSyncKey.isNotBlank()) {
                api.getClassHomework(session.syncServerUrl, session.classSyncKey)
                    .onSuccess { sharedHw = it }
            }
            api.getClassmeetings(studentId, dateStr, dateStr)
                .onSuccess { list ->
                    lessons = if (session.useCustomSchedule) {
                        val cfg = CustomScheduleConfig.fromJson(session.customScheduleJson)
                            .getOrDefault(CustomScheduleConfig())
                        ScheduleMerger.mergeForDay(cfg, cal.value, list, assignments)
                    } else {
                        list.filter { !it.isNoLessonSlot }
                            .map { cm ->
                                if (cm.assignments.isNotEmpty()) cm
                                else cm.copy(assignments = assignments.filter { it.classmeetingId == cm.effectiveId })
                            }
                            .sortedWith(compareBy({ it.effectiveLessonNumber ?: Int.MAX_VALUE }, { it.startTime ?: "" }))
                    }
                }
                .onFailure { error = it.localizedMessage }
            isLoading = false
        }
    }

    LaunchedEffect(studentId, cal.value.timeInMillis, session.useCustomSchedule, session.customScheduleJson) { loadDay() }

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
                    val next = (cal.value.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
                    cal.value = next
                }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Предыдущий день")
                }
                Text(
                    text = uiFmt.format(cal.value.time).replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleMedium
                )
                IconButton(onClick = {
                    val next = (cal.value.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
                    cal.value = next
                }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Следующий день")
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
            lessons.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Нет уроков на этот день", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(lessons) { lesson ->
                    val key = dayHwKey(currentDateStr, lesson)
                    val customHw = session.dayHomeworkOverrides[key] ?: sharedHw[key]?.text
                    LessonCard(
                        lesson = lesson,
                        customHomework = customHw,
                        homeworkOverrides = session.homeworkOverrides,
                        onEditHomework = {
                            editHwText = customHw ?: lesson.assignments.firstOrNull()?.let {
                                session.homeworkOverrides[it.effectiveId] ?: it.title
                            } ?: ""
                            editingLesson = currentDateStr to lesson
                        }
                    )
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
                                loadDay()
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LessonCard(
    lesson: ClassMeeting,
    customHomework: String? = null,
    homeworkOverrides: Map<Long, String> = emptyMap(),
    onEditHomework: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onEditHomework?.invoke() },
                onLongClick = { onEditHomework?.invoke() }
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = buildString {
                        lesson.effectiveLessonNumber?.let { append("$it. ") }
                        append(lesson.title)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                val allMarks = buildList {
                    lesson.marks.mapNotNull { m ->
                        m.displayMark.takeIf(String::isNotBlank)?.let { it.removeSuffix(".0") to m.weight }
                    }.forEach { add(it) }
                    lesson.assignments.mapNotNull { a ->
                        a.effectiveMark?.let { it.removeSuffix(".0") to a.weight }
                    }.forEach { add(it) }
                }
                if (allMarks.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        allMarks.forEach { (mark, weight) ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = mark,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    weight?.takeIf { it > 0.0 }?.let { w ->
                                        val wText = if (w % 1.0 == 0.0) w.toInt().toString() else w.toString()
                                        Text(
                                            text = "вес $wText",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            val meta = listOfNotNull(
                listOfNotNull(lesson.startTimeFormatted, lesson.endTimeFormatted).takeIf { it.isNotEmpty() }?.joinToString("–"),
                lesson.effectiveRoom?.let { "каб. $it" },
                lesson.effectiveTeacher
            ).joinToString(" • ")

            if (meta.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            lesson.effectiveTopic?.let { topic ->
                Spacer(Modifier.height(8.dp))
                Text(text = topic, style = MaterialTheme.typography.bodyMedium)
            }

            if (!customHomework.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                AssistChip(
                    onClick = { onEditHomework?.invoke() },
                    label = { Text(customHomework, maxLines = 3) },
                    leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                )
            } else {
                lesson.assignments.forEach { hw ->
                    val hwTitle = homeworkOverrides[hw.effectiveId]?.takeIf { it.isNotBlank() } ?: hw.title
                    Spacer(Modifier.height(8.dp))
                    AssistChip(
                        onClick = { onEditHomework?.invoke() },
                        label = { Text(hwTitle, maxLines = 2) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Assignment, contentDescription = null) }
                    )
                }
            }
        }
    }
}
