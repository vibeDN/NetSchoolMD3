package ru.netschool.md3.ui.screens.tabs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import ru.netschool.md3.data.api.NetSchoolApi
import ru.netschool.md3.data.model.TermInfo
import ru.netschool.md3.data.model.TermMark
import ru.netschool.md3.data.model.TotalItem
import java.util.Locale
import kotlin.math.roundToInt

private data class SelectedTermCell(
    val subjectId: Long,
    val subjectName: String,
    val termIndex: Int,
    val termInfo: TermInfo?,
    val termMark: TermMark?
)

private data class GradeEntry(
    val id: Long,
    val mark: Int,
    val weight: Double,
    val title: String,
    val date: String,
    val isFake: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    api: NetSchoolApi,
    studentId: Long
) {
    var totals by remember { mutableStateOf<List<TotalItem>>(emptyList()) }
    var subjectNames by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var terms by remember { mutableStateOf<List<TermInfo>>(emptyList()) }
    var currentTermAvg by remember { mutableStateOf<Map<Long, Double>>(emptyMap()) }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var selectedCell by remember { mutableStateOf<SelectedTermCell?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(studentId) {
        if (studentId == 0L) return@LaunchedEffect
        scope.launch {
            isLoading = true
            error = null
            val educations = api.getEducations(studentId).getOrDefault(emptyList())
            val schoolYearId = educations.firstOrNull { !it.isAddSchool }?.effectiveSchoolYearId
                ?: educations.firstOrNull()?.effectiveSchoolYearId
            val loadedSubjects = api.getSubjects(studentId, schoolYearId)
                .getOrDefault(emptyList())
                .associate { it.effectiveId to it.name }
            subjectNames = loadedSubjects
            val loadedTerms = api.getTerms(studentId, schoolYearId).getOrDefault(emptyList())
            terms = loadedTerms
            val currentTerm = loadedTerms.firstOrNull { it.isCurrent } ?: loadedTerms.getOrNull(1)
            api.getTotals(studentId, schoolYearId)
                .onSuccess { list ->
                    val filtered = list.filter { item ->
                        item.subjectName.isNotBlank() || item.subjectId in loadedSubjects
                    }.sortedBy { item ->
                        item.subjectName.takeIf { it.isNotBlank() } ?: loadedSubjects[item.subjectId] ?: ""
                    }
                    totals = filtered
                    val termId = currentTerm?.effectiveId
                    if (termId != null && termId != 0L) {
                        currentTermAvg = coroutineScope {
                            filtered.map { item ->
                                async {
                                    val avg = api.getSubjectPerformance(studentId, item.subjectId, termId)
                                        .getOrNull()?.averageMark
                                    if (avg != null) item.subjectId to avg else null
                                }
                            }.awaitAll().filterNotNull().toMap()
                        }
                    }
                }
                .onFailure { error = it.localizedMessage }
            isLoading = false
        }
    }

    when {
        isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        error != null -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(error!!, color = MaterialTheme.colorScheme.error)
        }
        totals.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Нет итоговых оценок", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        else -> Column(Modifier.fillMaxSize()) {
            Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(
                        text = "1–4 четв. • Экзамен • Итог (нажми на четверть для деталей)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Предмет",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        listOf("1ч", "2ч", "3ч", "4ч", "Экз", "Итог").forEach { col ->
                            Text(
                                text = col,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(36.dp)
                            )
                        }
                    }
                }
            }
            HorizontalDivider()

            LazyColumn(Modifier.fillMaxSize()) {
                items(totals, key = { it.subjectId }) { item ->
                    val resolvedSubject = item.subjectName.takeIf { it.isNotBlank() }
                        ?: subjectNames[item.subjectId]
                        ?: "Предмет #${item.subjectId}"
                    val termMarksList = item.effectiveTermMarks
                    val termCells = (0..3).map { idx -> termMarksList.getOrNull(idx) }
                    val extraCells = listOf(
                        item.examMark?.takeIf { it.isNotBlank() } ?: "—",
                        (item.finalMark ?: item.yearMark)?.takeIf { it.isNotBlank() } ?: "—"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = resolvedSubject,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        val currentTermIdx = terms.indexOfFirst { it.isCurrent }.takeIf { it >= 0 } ?: 1
                        termCells.forEachIndexed { idx, tm ->
                            val rawCell = formatCell(tm)
                            val avgFallback = if (rawCell == "—" && idx == currentTermIdx) {
                                currentTermAvg[item.subjectId]?.let {
                                    String.format(Locale("ru"), "%.2f", it)
                                }
                            } else null
                            val value = avgFallback ?: rawCell
                            Box(
                                modifier = Modifier
                                    .width(36.dp)
                                    .clickable {
                                        val matchedTerm = terms.firstOrNull { it.effectiveId == tm?.termId }
                                            ?: terms.getOrNull(idx)
                                        selectedCell = SelectedTermCell(
                                            subjectId = item.subjectId,
                                            subjectName = resolvedSubject,
                                            termIndex = idx + 1,
                                            termInfo = matchedTerm,
                                            termMark = tm
                                        )
                                    }
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val isCurrentAvg = avgFallback != null
                                Text(
                                    text = value,
                                    style = if (isCurrentAvg) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                                    color = when {
                                        value == "—" -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                        isCurrentAvg -> MaterialTheme.colorScheme.onSurfaceVariant
                                        else -> MaterialTheme.colorScheme.primary
                                    },
                                    fontWeight = if (value != "—" && !isCurrentAvg) FontWeight.SemiBold else FontWeight.Normal,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        extraCells.forEachIndexed { idx, value ->
                            Text(
                                text = value,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (value != "—" && idx == 1) FontWeight.Bold else FontWeight.Normal,
                                color = if (value == "—") MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(36.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                }
            }
        }
    }

    selectedCell?.let { cell ->
        TermMarksBottomSheet(
            api = api,
            studentId = studentId,
            cell = cell,
            onDismiss = { selectedCell = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TermMarksBottomSheet(
    api: NetSchoolApi,
    studentId: Long,
    cell: SelectedTermCell,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var loadingMarks by remember { mutableStateOf(true) }
    var fakeMode by remember { mutableStateOf(false) }
    var selectedWeightText by remember { mutableStateOf("10") }
    val realEntries = remember { mutableStateListOf<GradeEntry>() }
    val workingEntries = remember { mutableStateListOf<GradeEntry>() }
    var apiAvg by remember { mutableStateOf<Double?>(cell.termMark?.averageMark) }
    var nextFakeId by remember { mutableStateOf(-1L) }

    LaunchedEffect(cell) {
        loadingMarks = true
        val termId = cell.termMark?.termId?.takeIf { it != 0L } ?: cell.termInfo?.effectiveId
        val perf = api.getSubjectPerformance(studentId, cell.subjectId, termId).getOrNull()
        if (perf?.averageMark != null) apiAvg = perf.averageMark

        val perfMarks = (perf?.marks.orEmpty() + perf?.results.orEmpty()).mapIndexedNotNull { idx, m ->
            val num = m.displayMark?.removeSuffix(".0")?.toIntOrNull() ?: return@mapIndexedNotNull null
            GradeEntry(
                id = idx.toLong() + 1L,
                mark = num,
                weight = m.weight?.takeIf { it > 0 } ?: 10.0,
                title = m.assignmentName ?: m.assignmentTypeName ?: "Оценка",
                date = (m.date ?: m.assignmentDate ?: "").take(10)
            )
        }

        val loaded = if (perfMarks.isNotEmpty()) {
            perfMarks
        } else {
            val allAssignments = api.getAssignmentsForCurrentTerm(studentId).getOrDefault(emptyList())
            val start = cell.termInfo?.startDate?.take(10)
            val end = cell.termInfo?.endDate?.take(10)
            allAssignments.filter { a ->
                a.subjectId == cell.subjectId &&
                    a.effectiveMark?.removeSuffix(".0")?.toIntOrNull() != null &&
                    (start == null || end == null || (a.dueDate ?: a.assignmentDate ?: a.date ?: "").take(10).let { d ->
                        d.isBlank() || (d >= start && d <= end)
                    })
            }.map { a ->
                GradeEntry(
                    id = a.effectiveId,
                    mark = a.effectiveMark!!.removeSuffix(".0").toInt(),
                    weight = a.weight?.takeIf { it > 0 } ?: 10.0,
                    title = a.title,
                    date = (a.dueDate ?: a.assignmentDate ?: a.date ?: "").take(10)
                )
            }
        }

        realEntries.clear()
        realEntries.addAll(loaded)
        workingEntries.clear()
        workingEntries.addAll(loaded)
        loaded.firstOrNull()?.weight?.let { w ->
            selectedWeightText = if (w % 1.0 == 0.0) w.toInt().toString() else w.toString()
        }
        loadingMarks = false
    }

    val realAvg = remember(realEntries.toList(), apiAvg) {
        weightedAverage(realEntries) ?: apiAvg
    }
    val fakeAvg = remember(workingEntries.toList(), apiAvg) {
        weightedAverage(workingEntries) ?: apiAvg
    }
    val availableWeights = remember(realEntries.toList()) {
        (realEntries.map { it.weight } + listOf(10.0, 20.0, 30.0, 50.0))
            .distinct()
            .sorted()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(cell.subjectName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = cell.termInfo?.name?.takeIf { it.isNotBlank() } ?: "${cell.termIndex} четверть",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!fakeMode) {
                    Button(onClick = { fakeMode = true }) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                        Text("Узнать возможную")
                    }
                } else {
                    OutlinedButton(onClick = {
                        workingEntries.clear()
                        workingEntries.addAll(realEntries)
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                        Text("Сбросить")
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Текущий балл", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val realStr = realAvg?.let { String.format(Locale.US, "%.2f (итог %d)", it, it.roundToInt()) }
                            ?: (cell.termMark?.mark ?: "—")
                        Text(realStr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    if (fakeMode) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text("С фейк-правкой", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            val fakeStr = fakeAvg?.let { String.format(Locale.US, "%.2f (итог %d)", it, it.roundToInt()) } ?: "—"
                            Text(
                                text = fakeStr,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            if (fakeMode) {
                Text("Добавить фейк-оценку (выбери вес и оценку):", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    availableWeights.forEach { w ->
                        val wStr = if (w % 1.0 == 0.0) w.toInt().toString() else w.toString()
                        FilterChip(
                            selected = selectedWeightText == wStr,
                            onClick = { selectedWeightText = wStr },
                            label = { Text("вес $wStr", maxLines = 1) }
                        )
                    }
                    OutlinedTextField(
                        value = selectedWeightText,
                        onValueChange = { selectedWeightText = it },
                        label = { Text("Свой") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.width(84.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(5, 4, 3, 2).forEach { grade ->
                        Button(
                            onClick = {
                                val w = selectedWeightText.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 } ?: 10.0
                                workingEntries.add(
                                    0,
                                    GradeEntry(
                                        id = nextFakeId--,
                                        mark = grade,
                                        weight = w,
                                        title = "Фейк-оценка",
                                        date = "сейчас",
                                        isFake = true
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("+$grade")
                        }
                    }
                }
            }

            when {
                loadingMarks -> Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                workingEntries.isEmpty() -> Text(
                    text = "Нет подробных оценок за эту четверть (можно добавить фейк-оценки через «Узнать возможную»).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(workingEntries, key = { it.id }) { entry ->
                        val wStr = if (entry.weight % 1.0 == 0.0) entry.weight.toInt().toString() else entry.weight.toString()
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = if (entry.isFake) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                            else MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = if (entry.isFake) MaterialTheme.colorScheme.tertiaryContainer
                                    else MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${entry.mark}",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                    Text(entry.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = listOfNotNull(
                                            "вес $wStr",
                                            entry.date.takeIf { it.isNotBlank() }
                                        ).joinToString(" • "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (fakeMode) {
                                    IconButton(onClick = { workingEntries.remove(entry) }) {
                                        Icon(Icons.Default.Close, contentDescription = "Удалить")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("Закрыть") }
            }
        }
    }
}

private fun weightedAverage(entries: List<GradeEntry>): Double? {
    if (entries.isEmpty()) return null
    val totalWeight = entries.sumOf { it.weight }
    if (totalWeight <= 0.0) return null
    return entries.sumOf { it.mark * it.weight } / totalWeight
}

private fun formatCell(tm: TermMark?): String {
    if (tm == null) return "—"
    return tm.mark?.takeIf { it.isNotBlank() }
        ?: tm.averageMark?.let { String.format(Locale.US, "%.1f", it).removeSuffix(".0") }
        ?: "—"
}
