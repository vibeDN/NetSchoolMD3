package ru.netschool.md3.ui.screens.main

import android.content.Intent
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import kotlinx.coroutines.launch
import ru.netschool.md3.data.AuthStore
import ru.netschool.md3.data.SessionState
import ru.netschool.md3.data.api.NetSchoolApi
import ru.netschool.md3.data.model.OtaReleaseInfo
import ru.netschool.md3.data.model.StudentInfo
import java.io.File
import ru.netschool.md3.ui.screens.drawer.AnnouncementsScreen
import ru.netschool.md3.ui.screens.drawer.CustomScheduleScreen
import ru.netschool.md3.ui.screens.drawer.FeedingScreen
import ru.netschool.md3.ui.screens.drawer.PortfolioScreen
import ru.netschool.md3.ui.screens.drawer.ReferenceScreen
import ru.netschool.md3.ui.screens.drawer.SettingsScreen
import ru.netschool.md3.ui.screens.tabs.DayScreen
import ru.netschool.md3.ui.screens.tabs.MailScreen
import ru.netschool.md3.ui.screens.tabs.ResultScreen
import ru.netschool.md3.ui.screens.tabs.WeekScreen
import ru.netschool.md3.ui.screens.tabs.WorkScreen

enum class BottomTab(val label: String, val icon: ImageVector) {
    DAY("День", Icons.Default.Today),
    WEEK("Расписание", Icons.Default.DateRange),
    WORK("Д/З", Icons.AutoMirrored.Filled.Assignment),
    RESULTS("Итоги", Icons.Default.Grade),
    MAIL("Сообщения", Icons.Default.Mail)
}

enum class DrawerDest(val label: String, val icon: ImageVector) {
    NONE("", Icons.Default.Today),
    SCHEDULE("Своё расписание", Icons.Default.Schedule),
    ANNOUNCEMENTS("Объявления", Icons.Default.Campaign),
    PORTFOLIO("Портфолио", Icons.Default.EmojiEvents),
    REFERENCES("Справки", Icons.Default.Description),
    FEEDING("Питание", Icons.Default.Restaurant),
    SETTINGS("Настройки", Icons.Default.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    session: SessionState,
    api: NetSchoolApi,
    authStore: AuthStore,
    onLoggedOut: () -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var currentTab by remember { mutableStateOf(BottomTab.DAY) }
    var currentDrawerDest by remember { mutableStateOf(DrawerDest.NONE) }
    var students by remember { mutableStateOf<List<StudentInfo>>(emptyList()) }
    var availableOta by remember { mutableStateOf<OtaReleaseInfo?>(null) }
    var otaDownloading by remember { mutableStateOf(false) }
    var otaProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(session.syncServerUrl) {
        if (session.syncServerUrl.isNotBlank()) {
            val currentCode = runCatching {
                val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) pInfo.longVersionCode
                else @Suppress("DEPRECATION") pInfo.versionCode.toLong()
            }.getOrDefault(0L)
            api.checkOtaUpdate(session.syncServerUrl).onSuccess { ota ->
                if (ota.versionCode > currentCode) {
                    availableOta = ota
                }
            }
        }
    }

    LaunchedEffect(session.accessToken, session.serverId) {
        api.getStudents().onSuccess { list ->
            students = list
            val activeId = if (session.studentId == 0L && list.isNotEmpty()) {
                val id = list.first().effectiveId
                authStore.saveStudentId(id)
                id
            } else session.studentId
            if (activeId > 0L && session.classSyncKey.isBlank()) {
                api.getEducations(activeId).onSuccess { edus ->
                    val ed = edus.firstOrNull { !it.isAddSchool } ?: edus.firstOrNull()
                    val school = ed?.schoolName?.trim().orEmpty()
                    val cls = ed?.className?.trim().orEmpty()
                    if (school.isNotBlank() || cls.isNotBlank()) {
                        val autoKey = listOf(session.serverId.take(8), school, cls)
                            .filter { it.isNotBlank() }
                            .joinToString("_")
                            .replace(Regex("\\s+"), "_")
                            .lowercase()
                        authStore.saveSyncConfig(session.syncServerUrl, autoKey)
                    }
                }
            }
        }
        if (session.serverId.isNotBlank()) {
            api.getEndpoints().onSuccess { endpoints ->
                endpoints.firstOrNull { it.serverId == session.serverId }?.let { ep ->
                    authStore.saveEndpoint(
                        serverId = ep.serverId,
                        serverName = ep.name,
                        serverUrl = ep.url,
                        modulePortfolio = ep.modulePortfolio,
                        moduleReferences = ep.moduleReferences,
                        moduleSchoolFood = ep.moduleSchoolFood
                    )
                }
            }
        }
    }

    val activeStudent = students.firstOrNull { it.effectiveId == session.studentId } ?: students.firstOrNull()
    val effectiveStudentId = activeStudent?.effectiveId ?: session.studentId

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = activeStudent?.displayName ?: "NetSchool MD3",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = session.serverName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (students.size > 1) {
                    HorizontalDivider()
                    Text(
                        "Ученики",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    students.forEach { st ->
                        NavigationDrawerItem(
                            label = { Text(st.displayName) },
                            selected = st.effectiveId == effectiveStudentId,
                            onClick = {
                                scope.launch {
                                    authStore.saveStudentId(st.effectiveId)
                                    drawerState.close()
                                }
                            },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }

                HorizontalDivider(Modifier.padding(vertical = 8.dp))

                DrawerDest.entries.filter { dest ->
                    when (dest) {
                        DrawerDest.NONE -> false
                        DrawerDest.PORTFOLIO -> session.modulePortfolio
                        DrawerDest.REFERENCES -> session.moduleReferences
                        DrawerDest.FEEDING -> session.moduleSchoolFood
                        else -> true
                    }
                }.forEach { dest ->
                    NavigationDrawerItem(
                        icon = { Icon(dest.icon, contentDescription = null) },
                        label = { Text(dest.label) },
                        selected = currentDrawerDest == dest,
                        onClick = {
                            currentDrawerDest = dest
                            scope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }

                Spacer(Modifier.weight(1f))
                HorizontalDivider()
                NavigationDrawerItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) },
                    label = { Text("Выйти") },
                    selected = false,
                    onClick = {
                        scope.launch {
                            authStore.logout()
                            drawerState.close()
                            onLoggedOut()
                        }
                    },
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            if (currentDrawerDest != DrawerDest.NONE) currentDrawerDest.label
                            else activeStudent?.displayName ?: currentTab.label
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Меню")
                        }
                    },
                    actions = {
                        IconButton(onClick = { currentDrawerDest = DrawerDest.ANNOUNCEMENTS }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Объявления")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    BottomTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentDrawerDest == DrawerDest.NONE && currentTab == tab,
                            onClick = {
                                currentDrawerDest = DrawerDest.NONE
                                currentTab = tab
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = {
                                Text(
                                    text = tab.label,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Clip,
                                    fontSize = 10.sp,
                                    letterSpacing = (-0.3).sp
                                )
                            }
                        )
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (currentDrawerDest) {
                    DrawerDest.SCHEDULE -> CustomScheduleScreen(session, authStore)
                    DrawerDest.ANNOUNCEMENTS -> AnnouncementsScreen(api, effectiveStudentId)
                    DrawerDest.PORTFOLIO -> PortfolioScreen(api)
                    DrawerDest.REFERENCES -> ReferenceScreen(api, effectiveStudentId)
                    DrawerDest.FEEDING -> FeedingScreen()
                    DrawerDest.SETTINGS -> SettingsScreen(session, authStore, api) { ota ->
                        availableOta = ota
                    }
                    DrawerDest.NONE -> when (currentTab) {
                        BottomTab.DAY -> DayScreen(api, effectiveStudentId, session, authStore)
                        BottomTab.WEEK -> WeekScreen(api, effectiveStudentId, session, authStore)
                        BottomTab.WORK -> WorkScreen(api, effectiveStudentId, session, authStore)
                        BottomTab.RESULTS -> ResultScreen(api, effectiveStudentId)
                        BottomTab.MAIL -> MailScreen(api, effectiveStudentId)
                    }
                }
            }
        }
    }

    availableOta?.let { ota ->
        AlertDialog(
            onDismissRequest = { if (!otaDownloading) availableOta = null },
            title = { Text("Доступно обновление ${ota.versionName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (ota.changelog.isNotBlank()) {
                        Text(ota.changelog, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (ota.sizeBytes > 0) {
                        Text(
                            text = String.format(java.util.Locale.US, "Размер: %.2f МБ", ota.sizeBytes / (1024f * 1024f)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (otaDownloading) {
                        LinearProgressIndicator(
                            progress = { otaProgress },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !otaDownloading,
                    onClick = {
                        otaDownloading = true
                        otaProgress = 0f
                        scope.launch {
                            val dest = File(context.cacheDir, "ota_update.apk")
                            api.downloadOtaApk(session.syncServerUrl, dest) { p ->
                                otaProgress = p
                            }.onSuccess { apkFile ->
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    apkFile
                                )
                                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(uri, "application/vnd.android.package-archive")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(installIntent)
                                availableOta = null
                            }
                            otaDownloading = false
                        }
                    }
                ) {
                    Text(if (otaDownloading) "Скачивание..." else "Обновить")
                }
            },
            dismissButton = {
                if (!otaDownloading) {
                    TextButton(onClick = { availableOta = null }) {
                        Text("Позже")
                    }
                }
            }
        )
    }
}
