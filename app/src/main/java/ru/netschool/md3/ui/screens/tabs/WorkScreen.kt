package ru.netschool.md3.ui.screens.tabs

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.platform.LocalContext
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
import ru.netschool.md3.data.model.AssignmentItem
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private enum class StatusFilter(val label: String) {
    ALL("Все"),
    NONE("Ничего"),
    GRADED("Оценка"),
    OVERDUE("Просрочено")
}

private enum class DateFilter(val label: String) {
    ALL("Все даты"),
    TODAY("Сегодня"),
    WEEK("7 дней"),
    PAST("Прошедшие")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkScreen(
    api: NetSchoolApi,
    studentId: Long,
    session: SessionState,
    authStore: AuthStore
) {
    var allItems by remember { mutableStateOf<List<AssignmentItem>>(emptyList()) }
    var showPast by remember { mutableStateOf(false) }
    var onlyHomeworks by remember { mutableStateOf(false) }
    var statusFilter by remember { mutableStateOf(StatusFilter.ALL) }
    var dateFilter by remember { mutableStateOf(DateFilter.ALL) }
    var selectedSubject by remember { mutableStateOf<String?>(null) }
    var showFiltersSheet by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var selectedTask by remember { mutableStateOf<AssignmentItem?>(null) }
    var customTaskText by remember { mutableStateOf("") }
    var answerText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val weekLater = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(
            Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 7) }.time
        )
    }

    fun load() {
        if (studentId == 0L) return
        scope.launch {
            isLoading = true
            error = null
            api.getAssignmentsForCurrentTerm(
                studentId = studentId,
                onlyHomeWorks = if (onlyHomeworks) true else null
            )
                .onSuccess { allItems = it }
                .onFailure { error = it.localizedMessage }
            isLoading = false
        }
    }

    LaunchedEffect(studentId, onlyHomeworks) { load() }

    val subjects = remember(allItems) {
        allItems.mapNotNull { it.subjectName?.takeIf(String::isNotBlank) }.distinct().sorted()
    }

    val filtered = remember(allItems, statusFilter, dateFilter, selectedSubject, today, weekLater) {
        allItems.filter { item ->
            val d = (item.dueDate ?: item.date ?: "").take(10)
            val hasMark = item.effectiveMark != null
            val isOverdue = item.duty

            val statusOk = when (statusFilter) {
                StatusFilter.ALL -> true
                StatusFilter.NONE -> !hasMark && !isOverdue
                StatusFilter.GRADED -> hasMark
                StatusFilter.OVERDUE -> isOverdue
            }
            val dateOk = when (dateFilter) {
                DateFilter.ALL -> true
                DateFilter.TODAY -> d == today
                DateFilter.WEEK -> d.isNotBlank() && d >= today && d <= weekLater
                DateFilter.PAST -> d.isNotBlank() && d < today
            }
            val subjectOk = selectedSubject == null || item.subjectName == selectedSubject
            statusOk && dateOk && subjectOk
        }
    }

    val (upcomingItems, pastItems) = remember(filtered, today) {
        val (up, past) = filtered.partition {
            val d = (it.dueDate ?: it.date ?: "").take(10)
            d.isNotBlank() && d >= today
        }
        up.sortedBy { it.dueDate ?: it.date ?: "" } to past.sortedByDescending { it.dueDate ?: it.date ?: "" }
    }

    val activeFiltersCount = listOfNotNull(
        statusFilter.takeIf { it != StatusFilter.ALL },
        dateFilter.takeIf { it != DateFilter.ALL },
        selectedSubject
    ).size + if (onlyHomeworks) 1 else 0

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = { showFiltersSheet = true }) {
                BadgedBox(
                    badge = {
                        if (activeFiltersCount > 0) {
                            Badge { Text("$activeFiltersCount") }
                        }
                    }
                ) {
                    Icon(Icons.Default.FilterList, contentDescription = null)
                }
                Text("Фильтры", modifier = Modifier.padding(start = 8.dp))
            }
            FilterChip(
                selected = onlyHomeworks,
                onClick = { onlyHomeworks = !onlyHomeworks },
                label = { Text("Только ДЗ") }
            )
            if (activeFiltersCount > 0) {
                TextButton(onClick = {
                    statusFilter = StatusFilter.ALL
                    dateFilter = DateFilter.ALL
                    selectedSubject = null
                    onlyHomeworks = false
                }) {
                    Text("Сброс")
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
            upcomingItems.isEmpty() && pastItems.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Заданий не найдено", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (upcomingItems.isEmpty() && dateFilter != DateFilter.PAST) {
                    item(key = "no_upcoming") {
                        Text(
                            text = "Актуальных заданий нет",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                } else {
                    items(upcomingItems) { task ->
                        val overrideText = session.homeworkOverrides[task.effectiveId]
                        AssignmentCard(task, overrideText) {
                            selectedTask = task
                            customTaskText = overrideText ?: task.title
                            answerText = ""
                        }
                    }
                }

                if (pastItems.isNotEmpty()) {
                    val autoExpandPast = dateFilter == DateFilter.PAST || statusFilter == StatusFilter.OVERDUE
                    val expanded = showPast || autoExpandPast
                    item(key = "past_header") {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .clickable { showPast = !showPast }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Более старые задания (${pastItems.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Medium
                                )
                                Icon(
                                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null
                                )
                            }
                        }
                    }
                    if (expanded) {
                        items(pastItems) { task ->
                            val overrideText = session.homeworkOverrides[task.effectiveId]
                            AssignmentCard(task, overrideText) {
                                selectedTask = task
                                customTaskText = overrideText ?: task.title
                                answerText = ""
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFiltersSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFiltersSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Фильтры Д/З", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)

                Text("Статус", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusFilter.entries.forEach { st ->
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { statusFilter = st },
                            label = { Text(st.label, maxLines = 1) }
                        )
                    }
                }

                Text("Дата", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DateFilter.entries.forEach { df ->
                        FilterChip(
                            selected = dateFilter == df,
                            onClick = { dateFilter = df },
                            label = { Text(df.label, maxLines = 1) }
                        )
                    }
                }

                if (subjects.isNotEmpty()) {
                    Text("Предмет", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedSubject == null,
                            onClick = { selectedSubject = null },
                            label = { Text("Все", maxLines = 1) }
                        )
                        subjects.forEach { subj ->
                            FilterChip(
                                selected = selectedSubject == subj,
                                onClick = { selectedSubject = if (selectedSubject == subj) null else subj },
                                label = { Text(subj, maxLines = 1) }
                            )
                        }
                    }
                }

                Button(
                    onClick = { showFiltersSheet = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Применить")
                }
            }
        }
    }

    selectedTask?.let { task ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val context = LocalContext.current
        val isOverridden = task.effectiveId in session.homeworkOverrides
        var uploadStatus by remember(task.effectiveId) { mutableStateOf<String?>(null) }
        var isUploading by remember(task.effectiveId) { mutableStateOf(false) }

        val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                isUploading = true
                uploadStatus = "Загрузка файла..."
                val name = context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx != -1 && cursor.moveToFirst()) cursor.getString(idx) else null
                } ?: "attachment_${System.currentTimeMillis()}"
                val mime = context.contentResolver.getType(uri)
                scope.launch {
                    api.uploadAnswerFile(task.effectiveId, studentId, uri, name, mime)
                        .onSuccess { uploadStatus = "Файл «$name» отправлен учителю" }
                        .onFailure { uploadStatus = "Ошибка: ${it.localizedMessage}" }
                    isUploading = false
                }
            }
        }

        ModalBottomSheet(
            onDismissRequest = { selectedTask = null },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(task.subjectName ?: "Задание", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                task.description?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                OutlinedTextField(
                    value = customTaskText,
                    onValueChange = { customTaskText = it },
                    label = { Text("Изменить текст Д/З") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        scope.launch {
                            val valueToSave = customTaskText.takeIf { it.isNotBlank() && it != task.title }
                            authStore.saveHomeworkOverride(task.effectiveId, valueToSave)
                            selectedTask = null
                        }
                    }) {
                        Text("Себе")
                    }
                    if (session.syncServerUrl.isNotBlank() && session.classSyncKey.isNotBlank()) {
                        val dateKey = (task.dueDate ?: task.date ?: "").take(10)
                        val classHwKey = "${dateKey}_${task.subjectName ?: ""}_${task.effectiveId}"
                        OutlinedButton(onClick = {
                            scope.launch {
                                val valueToSave = customTaskText.trim()
                                authStore.saveHomeworkOverride(task.effectiveId, valueToSave.ifBlank { null })
                                api.putClassHomework(
                                    serverUrl = session.syncServerUrl,
                                    classKey = session.classSyncKey,
                                    hwKey = classHwKey,
                                    text = valueToSave,
                                    authorName = "Класс"
                                )
                                selectedTask = null
                            }
                        }) {
                            Text("Всему классу")
                        }
                    }
                    if (isOverridden) {
                        TextButton(onClick = {
                            scope.launch {
                                authStore.saveHomeworkOverride(task.effectiveId, null)
                                selectedTask = null
                            }
                        }) {
                            Text("Сбросить")
                        }
                    }
                }

                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                Text("Ответ учителю в СГО", style = MaterialTheme.typography.titleSmall)

                OutlinedTextField(
                    value = answerText,
                    onValueChange = { answerText = it },
                    label = { Text("Текстовый ответ") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        enabled = !isUploading,
                        onClick = { filePicker.launch("*/*") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                        Text("Прикрепить файл")
                    }
                    Button(
                        enabled = answerText.isNotBlank() && !isUploading,
                        onClick = {
                            scope.launch {
                                api.submitAnswerText(task.effectiveId, studentId, answerText)
                                    .onSuccess {
                                        uploadStatus = "Текстовый ответ отправлен"
                                        load()
                                    }
                                    .onFailure { uploadStatus = "Ошибка: ${it.localizedMessage}" }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Отправить")
                    }
                }
                uploadStatus?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AssignmentCard(
    task: AssignmentItem,
    overrideText: String?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = task.subjectName ?: "Предмет",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (!overrideText.isNullOrBlank()) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Исправлено",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.height(14.dp)
                        )
                    }
                    if (task.duty) {
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = "Просрочено",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
                task.effectiveMark?.let { mark ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = mark.removeSuffix(".0"),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = overrideText?.takeIf { it.isNotBlank() } ?: task.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            val date = task.dueDate ?: task.date
            val weightStr = task.weight?.takeIf { it > 0.0 }?.let { w ->
                val wText = if (w % 1.0 == 0.0) w.toInt().toString() else w.toString()
                "Вес: $wText"
            }
            val subMeta = listOfNotNull(
                date?.takeIf { it.isNotBlank() }?.let { "Срок: ${it.take(10)}" },
                weightStr
            ).joinToString(" • ")
            if (subMeta.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subMeta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
