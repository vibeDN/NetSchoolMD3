package ru.netschool.md3.ui.screens.drawer

import android.text.Html
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ru.netschool.md3.data.AppLogger
import ru.netschool.md3.data.AuthStore
import ru.netschool.md3.data.SessionState
import ru.netschool.md3.data.api.NetSchoolApi
import ru.netschool.md3.data.model.AnnouncementItem
import ru.netschool.md3.data.model.CustomScheduleConfig
import ru.netschool.md3.data.model.PortfolioItem
import ru.netschool.md3.data.model.ReferenceType
import ru.netschool.md3.ui.theme.ThemeMode

private fun decodeHtml(raw: String): String =
    Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString().trim()

@Composable
fun AnnouncementsScreen(api: NetSchoolApi, studentId: Long) {
    var items by remember { mutableStateOf<List<AnnouncementItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(studentId) {
        isLoading = true
        api.getAnnouncements(studentId)
            .onSuccess { items = it }
            .onFailure { error = it.localizedMessage }
        isLoading = false
    }

    when {
        isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        error != null -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            val friendly = if (error!!.contains("403")) {
                "Раздел «Справки» отключён в вашей школе / регионе."
            } else error!!
            Text(friendly, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Объявлений нет", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(items) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(decodeHtml(item.title ?: item.name ?: "Объявление"), style = MaterialTheme.typography.titleMedium)
                        (item.text ?: item.description)?.let {
                            Spacer(Modifier.height(6.dp))
                            Text(decodeHtml(it), style = MaterialTheme.typography.bodyMedium)
                        }
                        item.attachments.forEach { att ->
                            Spacer(Modifier.height(6.dp))
                            AssistChip(
                                onClick = {},
                                label = { Text(att.displayName, maxLines = 1) },
                                leadingIcon = { Icon(Icons.Default.AttachFile, contentDescription = null) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PortfolioScreen(api: NetSchoolApi) {
    var items by remember { mutableStateOf<List<PortfolioItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        api.getPortfolios()
            .onSuccess { items = it }
            .onFailure { error = it.localizedMessage }
        isLoading = false
    }

    when {
        isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        error != null -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            val friendly = if (error!!.contains("403")) {
                "Раздел «Справки» отключён в вашей школе / регионе."
            } else error!!
            Text(friendly, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Портфолио пусто", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(items) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(item.title ?: item.name ?: "Достижение", style = MaterialTheme.typography.titleMedium)
                        item.category?.let {
                            Spacer(Modifier.height(4.dp))
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        item.description?.let {
                            Spacer(Modifier.height(6.dp))
                            Text(it, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReferenceScreen(api: NetSchoolApi, studentId: Long) {
    var types by remember { mutableStateOf<List<ReferenceType>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(studentId) {
        isLoading = true
        api.getReferenceTypes(studentId)
            .onSuccess { types = it }
            .onFailure { error = it.localizedMessage }
        isLoading = false
    }

    when {
        isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        error != null -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            val friendly = if (error!!.contains("403")) {
                "Раздел «Справки» отключён в вашей школе / регионе."
            } else error!!
            Text(friendly, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        types.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Доступных справок нет", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(types) { ref ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    ListItem(
                        headlineContent = { Text(ref.name) },
                        supportingContent = ref.description?.let { { Text(it) } }
                    )
                }
            }
        }
    }
}

@Composable
fun FeedingScreen() {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(
            "Раздел «Питание» зависит от регионального модуля школы.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SettingsScreen(
    session: SessionState,
    authStore: AuthStore,
    api: NetSchoolApi,
    onOtaFound: (ru.netschool.md3.data.model.OtaReleaseInfo) -> Unit
) {
    val scope = rememberCoroutineScope()
    var otaStatus by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Внешний вид (Material 3)", style = MaterialTheme.typography.titleMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                ThemeMode.SYSTEM to "Системная",
                ThemeMode.LIGHT to "Светлая",
                ThemeMode.DARK to "Тёмная"
            ).forEach { (mode, label) ->
                FilterChip(
                    selected = session.themeMode == mode,
                    onClick = { scope.launch { authStore.saveTheme(mode, session.dynamicColor) } },
                    label = { Text(label) }
                )
            }
        }

        ListItem(
            headlineContent = { Text("Динамические цвета (Material You)") },
            supportingContent = { Text("Использовать палитру обоев на Android 12+") },
            trailingContent = {
                Switch(
                    checked = session.dynamicColor,
                    onCheckedChange = { enabled ->
                        scope.launch { authStore.saveTheme(session.themeMode, enabled) }
                    }
                )
            }
        )

        ListItem(
            headlineContent = { Text("Сервер региона") },
            supportingContent = { Text("${session.serverName}\n${session.serverUrl}") }
        )

        Spacer(Modifier.height(4.dp))
        Text("Общее Д/З класса (Cloudflare)", style = MaterialTheme.typography.titleMedium)

        var syncUrl by remember(session.syncServerUrl) { mutableStateOf(session.syncServerUrl) }
        var classKey by remember(session.classSyncKey) { mutableStateOf(session.classSyncKey) }
        var syncSavedMsg by remember { mutableStateOf(false) }

        OutlinedTextField(
            value = syncUrl,
            onValueChange = { syncUrl = it; syncSavedMsg = false },
            label = { Text("URL Worker-а") },
            placeholder = { Text("https://netschool-class-hw.xxx.workers.dev") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = classKey,
            onValueChange = { classKey = it; syncSavedMsg = false },
            label = { Text("Код класса (общий с одноклассниками)") },
            placeholder = { Text("samara-41-7a") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Button(onClick = {
                scope.launch {
                    authStore.saveSyncConfig(syncUrl, classKey)
                    syncSavedMsg = true
                }
            }) {
                Text("Сохранить")
            }
            if (syncSavedMsg) {
                Text("Сохранено", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
            }
            OutlinedButton(onClick = {
                scope.launch {
                    otaStatus = "Проверка..."
                    api.checkOtaUpdate(syncUrl).onSuccess { ota ->
                        if (ota.versionCode > 0L) {
                            otaStatus = "На сервере: ${ota.versionName} (build ${ota.versionCode})"
                            onOtaFound(ota)
                        } else {
                            otaStatus = "Обновлений нет"
                        }
                    }.onFailure {
                        otaStatus = "Ошибка: ${it.localizedMessage}"
                    }
                }
            }) {
                Text("Проверить OTA")
            }
        }
        otaStatus?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        val ctx = LocalContext.current
        val clipboard = LocalClipboardManager.current
        var logFeedback by remember { mutableStateOf<String?>(null) }
        val saveLogLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("text/plain")
        ) { uri ->
            if (uri != null) {
                runCatching {
                    ctx.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(AppLogger.read(ctx).toByteArray(Charsets.UTF_8))
                    }
                    logFeedback = "Лог сохранён в файл"
                }.onFailure {
                    logFeedback = "Ошибка сохранения: ${it.localizedMessage}"
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text("Логи приложения", style = MaterialTheme.typography.titleMedium)
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = { saveLogLauncher.launch("netschool-md3-logs.txt") }) {
                Text("Скачать (.txt)")
            }
            OutlinedButton(onClick = {
                clipboard.setText(AnnotatedString(AppLogger.read(ctx)))
                logFeedback = "Скопировано в буфер"
            }) {
                Text("Копировать")
            }
            OutlinedButton(onClick = {
                AppLogger.clear(ctx)
                logFeedback = "Логи очищены"
            }) {
                Text("Очистить")
            }
        }
        logFeedback?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomScheduleScreen(
    session: SessionState,
    authStore: AuthStore
) {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var importError by remember { mutableStateOf<String?>(null) }

    val config = remember(session.customScheduleJson) {
        CustomScheduleConfig.fromJson(session.customScheduleJson).getOrDefault(CustomScheduleConfig())
    }
    val dayNames = listOf(
        "1" to "Понедельник",
        "2" to "Вторник",
        "3" to "Среда",
        "4" to "Четверг",
        "5" to "Пятница",
        "6" to "Суббота"
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ListItem(
                headlineContent = { Text("Своё расписание") },
                supportingContent = { Text("${config.name} • накладывается поверх уроков СГО") },
                trailingContent = {
                    Switch(
                        checked = session.useCustomSchedule,
                        onCheckedChange = { enabled ->
                            scope.launch { authStore.saveCustomSchedule(enabled) }
                        }
                    )
                }
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = {
                    importText = config.toPrettyJson()
                    importError = null
                    showImportDialog = true
                }) {
                    Text("Импорт JSON")
                }
                OutlinedButton(onClick = {
                    clipboard.setText(AnnotatedString(config.toPrettyJson()))
                }) {
                    Text("Экспорт JSON")
                }
                OutlinedButton(onClick = {
                    scope.launch {
                        authStore.saveCustomSchedule(false, CustomScheduleConfig().toPrettyJson())
                    }
                }) {
                    Text("Очистить")
                }
            }
        }

        dayNames.forEach { (key, title) ->
            val slots = config.days[key].orEmpty()
            if (slots.isNotEmpty()) {
                item(key = "day_$key") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(6.dp))
                            slots.forEach { slot ->
                                val bell = config.bellFor(slot.number)
                                val timeStr = bell?.let { "${it.start}–${it.end}" } ?: ""
                                val roomStr = slot.room.takeIf { it.isNotBlank() }?.let { " • каб. $it" } ?: ""
                                Text(
                                    text = "${slot.number}. ${slot.subject} ($timeStr$roomStr)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Импорт расписания (JSON)") },
            text = {
                Column {
                    OutlinedTextField(
                        value = importText,
                        onValueChange = { importText = it },
                        modifier = Modifier.fillMaxWidth().height(260.dp),
                        label = { Text("JSON конфиг") }
                    )
                    importError?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    CustomScheduleConfig.fromJson(importText)
                        .onSuccess { parsed ->
                            scope.launch {
                                authStore.saveCustomSchedule(true, parsed.toPrettyJson())
                                showImportDialog = false
                            }
                        }
                        .onFailure { importError = "Некорректный JSON: ${it.localizedMessage}" }
                }) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}
