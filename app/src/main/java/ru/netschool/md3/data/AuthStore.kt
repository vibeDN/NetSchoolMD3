package ru.netschool.md3.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import ru.netschool.md3.ui.theme.ThemeMode

private val Context.dataStore by preferencesDataStore(name = "netschool_md3_prefs")

data class SessionState(
    val accessToken: String = "",
    val refreshToken: String = "",
    val expiresAtMs: Long = 0L,
    val serverId: String = "",
    val serverName: String = "",
    val serverUrl: String = "",
    val studentId: Long = 0L,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val pinCode: String = "",
    val useCustomSchedule: Boolean = false,
    val customScheduleJson: String = "",
    val homeworkOverrides: Map<Long, String> = emptyMap(),
    val dayHomeworkOverrides: Map<String, String> = emptyMap(),
    val modulePortfolio: Boolean = true,
    val moduleReferences: Boolean = false,
    val moduleSchoolFood: Boolean = false,
    val syncServerUrl: String = "https://netschool-class-hw.fokus2082.workers.dev",
    val classSyncKey: String = ""
) {
    val isAuthorized: Boolean get() = accessToken.isNotBlank() && serverUrl.isNotBlank()
}

class AuthStore(private val context: Context) {

    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val EXPIRES_AT_MS = longPreferencesKey("expires_at_ms")
        val SERVER_ID = stringPreferencesKey("server_id")
        val SERVER_NAME = stringPreferencesKey("server_name")
        val SERVER_URL = stringPreferencesKey("server_url")
        val STUDENT_ID = longPreferencesKey("student_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val PIN_CODE = stringPreferencesKey("pin_code")
        val USE_CUSTOM_SCHEDULE = booleanPreferencesKey("use_custom_schedule")
        val CUSTOM_SCHEDULE_JSON = stringPreferencesKey("custom_schedule_json")
        val HOMEWORK_OVERRIDES = stringPreferencesKey("homework_overrides_json")
        val DAY_HOMEWORK_OVERRIDES = stringPreferencesKey("day_homework_overrides_json")
        val MODULE_PORTFOLIO = booleanPreferencesKey("module_portfolio")
        val MODULE_REFERENCES = booleanPreferencesKey("module_references")
        val MODULE_SCHOOL_FOOD = booleanPreferencesKey("module_school_food")
        val SYNC_SERVER_URL = stringPreferencesKey("sync_server_url")
        val CLASS_SYNC_KEY = stringPreferencesKey("class_sync_key")
    }

    val sessionFlow: Flow<SessionState> = context.dataStore.data.map { prefs ->
        SessionState(
            accessToken = prefs[Keys.ACCESS_TOKEN] ?: "",
            refreshToken = prefs[Keys.REFRESH_TOKEN] ?: "",
            expiresAtMs = prefs[Keys.EXPIRES_AT_MS] ?: 0L,
            serverId = prefs[Keys.SERVER_ID] ?: "",
            serverName = prefs[Keys.SERVER_NAME] ?: "",
            serverUrl = prefs[Keys.SERVER_URL] ?: "",
            studentId = prefs[Keys.STUDENT_ID] ?: 0L,
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
            }.getOrDefault(ThemeMode.SYSTEM),
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true,
            pinCode = prefs[Keys.PIN_CODE] ?: "",
            useCustomSchedule = prefs[Keys.USE_CUSTOM_SCHEDULE] ?: false,
            customScheduleJson = prefs[Keys.CUSTOM_SCHEDULE_JSON] ?: "",
            homeworkOverrides = runCatching {
                val raw = prefs[Keys.HOMEWORK_OVERRIDES] ?: ""
                if (raw.isBlank()) emptyMap()
                else Json.decodeFromString<Map<Long, String>>(raw)
            }.getOrDefault(emptyMap()),
            dayHomeworkOverrides = runCatching {
                val raw = prefs[Keys.DAY_HOMEWORK_OVERRIDES] ?: ""
                if (raw.isBlank()) emptyMap()
                else Json.decodeFromString<Map<String, String>>(raw)
            }.getOrDefault(emptyMap()),
            modulePortfolio = prefs[Keys.MODULE_PORTFOLIO] ?: true,
            moduleReferences = prefs[Keys.MODULE_REFERENCES] ?: false,
            moduleSchoolFood = prefs[Keys.MODULE_SCHOOL_FOOD] ?: false,
            syncServerUrl = prefs[Keys.SYNC_SERVER_URL] ?: "https://netschool-class-hw.fokus2082.workers.dev",
            classSyncKey = prefs[Keys.CLASS_SYNC_KEY] ?: ""
        )
    }

    suspend fun current(): SessionState = sessionFlow.first()

    suspend fun saveTokens(accessToken: String, refreshToken: String, expiresInSec: Long) {
        val expiresAt = System.currentTimeMillis() + expiresInSec * 1000L
        context.dataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
            prefs[Keys.EXPIRES_AT_MS] = expiresAt
        }
    }

    suspend fun saveEndpoint(
        serverId: String,
        serverName: String,
        serverUrl: String,
        modulePortfolio: Boolean = true,
        moduleReferences: Boolean = false,
        moduleSchoolFood: Boolean = false
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SERVER_ID] = serverId
            prefs[Keys.SERVER_NAME] = serverName
            prefs[Keys.SERVER_URL] = serverUrl
            prefs[Keys.MODULE_PORTFOLIO] = modulePortfolio
            prefs[Keys.MODULE_REFERENCES] = moduleReferences
            prefs[Keys.MODULE_SCHOOL_FOOD] = moduleSchoolFood
        }
    }

    suspend fun saveStudentId(studentId: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.STUDENT_ID] = studentId
        }
    }

    suspend fun saveTheme(themeMode: ThemeMode, dynamicColor: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.name
            prefs[Keys.DYNAMIC_COLOR] = dynamicColor
        }
    }

    suspend fun savePin(pin: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PIN_CODE] = pin
        }
    }

    suspend fun saveCustomSchedule(enabled: Boolean, json: String? = null) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USE_CUSTOM_SCHEDULE] = enabled
            if (json != null) prefs[Keys.CUSTOM_SCHEDULE_JSON] = json
        }
    }

    suspend fun saveHomeworkOverride(assignmentId: Long, customText: String?) {
        context.dataStore.edit { prefs ->
            val current = runCatching {
                val raw = prefs[Keys.HOMEWORK_OVERRIDES] ?: ""
                if (raw.isBlank()) emptyMap()
                else Json.decodeFromString<Map<Long, String>>(raw)
            }.getOrDefault(emptyMap()).toMutableMap()
            if (customText.isNullOrBlank()) current.remove(assignmentId)
            else current[assignmentId] = customText
            prefs[Keys.HOMEWORK_OVERRIDES] = Json.encodeToString(current)
        }
    }

    suspend fun saveDayHomeworkOverride(key: String, customText: String?) {
        context.dataStore.edit { prefs ->
            val current = runCatching {
                val raw = prefs[Keys.DAY_HOMEWORK_OVERRIDES] ?: ""
                if (raw.isBlank()) emptyMap()
                else Json.decodeFromString<Map<String, String>>(raw)
            }.getOrDefault(emptyMap()).toMutableMap()
            if (customText.isNullOrBlank()) current.remove(key)
            else current[key] = customText
            prefs[Keys.DAY_HOMEWORK_OVERRIDES] = Json.encodeToString(current)
        }
    }

    suspend fun saveSyncConfig(serverUrl: String, classKey: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SYNC_SERVER_URL] = serverUrl.trim().trimEnd('/')
            prefs[Keys.CLASS_SYNC_KEY] = classKey.trim()
        }
    }

    suspend fun logout() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.ACCESS_TOKEN)
            prefs.remove(Keys.REFRESH_TOKEN)
            prefs.remove(Keys.EXPIRES_AT_MS)
            prefs.remove(Keys.STUDENT_ID)
        }
    }
}
