package ru.netschool.md3.data.api

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import okhttp3.FormBody
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import ru.netschool.md3.data.AppLogger
import ru.netschool.md3.data.AuthStore
import ru.netschool.md3.data.model.AnnouncementItem
import ru.netschool.md3.data.model.AssignmentDetail
import ru.netschool.md3.data.model.AssignmentItem
import ru.netschool.md3.data.model.ClassMeeting
import ru.netschool.md3.data.model.EducationInfo
import ru.netschool.md3.data.model.EndpointsResponse
import ru.netschool.md3.data.model.MailMessage
import ru.netschool.md3.data.model.PortfolioItem
import ru.netschool.md3.data.model.ReferenceType
import ru.netschool.md3.data.model.OtaReleaseInfo
import ru.netschool.md3.data.model.RegionEndpoint
import ru.netschool.md3.data.model.SharedHomeworkItem
import ru.netschool.md3.data.model.SharedHomeworkResponse
import ru.netschool.md3.data.model.StudentInfo
import ru.netschool.md3.data.model.SubjectInfo
import ru.netschool.md3.data.model.SubjectPerformanceResponse
import ru.netschool.md3.data.model.TermInfo
import ru.netschool.md3.data.model.TokenResponse
import ru.netschool.md3.data.model.TotalItem
import ru.netschool.md3.data.model.UserEndpointItem
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class NetSchoolApi(
    private val context: Context,
    private val authStore: AuthStore
) {

    private data class CacheEntry(val body: String, val timestampMs: Long)
    private val getCache = ConcurrentHashMap<String, CacheEntry>()
    private val cacheTtlMs = 45_000L
    private val offlineDir: File by lazy {
        File(context.filesDir, "offline_cache").apply { mkdirs() }
    }

    fun clearCache() {
        getCache.clear()
        offlineDir.listFiles()?.forEach { it.delete() }
    }

    private fun cacheFileFor(key: String): File {
        val digest = MessageDigest.getInstance("SHA-256").digest(key.toByteArray())
        val hex = digest.joinToString("") { "%02x".format(it) }
        return File(offlineDir, "$hex.json")
    }

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    private val http = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    // --- Gateway ---

    suspend fun getEndpoints(): Result<List<RegionEndpoint>> = runCatching {
        val body = executeGet("${NetSchoolConfig.GATEWAY_URL}/mobile/parent/end-points", withAuth = false)
        json.decodeFromString<EndpointsResponse>(body).items
    }

    // --- Identity / OAuth ---

    suspend fun exchangeDeviceCode(deviceCode: String): Result<TokenResponse> = runCatching {
        val form = FormBody.Builder()
            .add("grant_type", "urn:ietf:params:oauth:grant-type:device_code")
            .add("device_code", deviceCode)
            .add("client_id", NetSchoolConfig.CLIENT_ID)
            .add("client_secret", NetSchoolConfig.CLIENT_SECRET)
            .add("appVersion", NetSchoolConfig.APP_VERSION)
            .build()
        val body = executePostForm("${NetSchoolConfig.IDENTITY_URL}/connect/token", form, withAuth = false)
        val tokens = json.decodeFromString<TokenResponse>(body)
        authStore.saveTokens(tokens.accessToken, tokens.refreshToken, tokens.expiresIn)
        tokens
    }

    suspend fun refreshToken(): Boolean {
        val session = authStore.current()
        if (session.refreshToken.isBlank()) return false
        return runCatching {
            val form = FormBody.Builder()
                .add("grant_type", "refresh_token")
                .add("refresh_token", session.refreshToken)
                .add("client_id", NetSchoolConfig.CLIENT_ID)
                .add("client_secret", NetSchoolConfig.CLIENT_SECRET)
                .build()
            val body = executePostForm("${NetSchoolConfig.IDENTITY_URL}/connect/token", form, withAuth = false)
            val tokens = json.decodeFromString<TokenResponse>(body)
            authStore.saveTokens(tokens.accessToken, tokens.refreshToken, tokens.expiresIn)
            true
        }.getOrDefault(false)
    }

    suspend fun getUserEndpoints(): Result<List<UserEndpointItem>> = runCatching {
        val body = executeGet("${NetSchoolConfig.IDENTITY_URL}/users/endpoints", withAuth = true)
        json.decodeFromString<List<UserEndpointItem>>(body)
    }

    // --- Regional SGO API ---

    private suspend fun regionalBase(): String {
        val url = authStore.current().serverUrl.trimEnd('/')
        check(url.isNotBlank()) { "Не выбран региональный сервер" }
        return url
    }

    suspend fun initialize(): Result<Unit> = runCatching {
        executePostJson("${regionalBase()}/initialize", "{}", withAuth = true)
        Unit
    }

    suspend fun getStudents(): Result<List<StudentInfo>> = runCatching {
        val body = executeGet("${regionalBase()}/users", mapOf("v" to "2"), withAuth = true)
        val elem = json.parseToJsonElement(body)
        when (elem) {
            is JsonArray -> elem.map { json.decodeFromJsonElement<StudentInfo>(it) }
            is JsonObject -> {
                val studentsEl = elem["students"] ?: elem["users"] ?: elem["items"]
                if (studentsEl is JsonArray) {
                    studentsEl.map { json.decodeFromJsonElement<StudentInfo>(it) }
                } else {
                    listOf(json.decodeFromJsonElement<StudentInfo>(elem))
                }
            }
            else -> emptyList()
        }
    }

    suspend fun getEducations(studentId: Long): Result<List<EducationInfo>> = runCatching {
        val body = executeGet("${regionalBase()}/education", mapOf("studentId" to studentId.toString()), withAuth = true)
        parseListOrItems(body)
    }

    suspend fun getTerms(studentId: Long, schoolYearId: Long? = null): Result<List<TermInfo>> = runCatching {
        val params = buildMap {
            put("studentId", studentId.toString())
            if (schoolYearId != null) put("schoolYearId", schoolYearId.toString())
        }
        val body = executeGet("${regionalBase()}/terms", params, withAuth = true)
        parseListOrItems(body)
    }

    suspend fun getSubjects(studentId: Long, schoolYearId: Long? = null): Result<List<SubjectInfo>> = runCatching {
        val params = buildMap {
            put("studentId", studentId.toString())
            if (schoolYearId != null) put("schoolYearId", schoolYearId.toString())
        }
        val body = executeGet("${regionalBase()}/subjects", params, withAuth = true)
        parseListOrItems(body)
    }

    suspend fun getClassmeetings(
        studentId: Long,
        startDate: String,
        endDate: String
    ): Result<List<ClassMeeting>> = runCatching {
        val params = mapOf(
            "studentIds" to studentId.toString(),
            "startDate" to startDate,
            "endDate" to endDate
        )
        val body = executeGet("${regionalBase()}/classmeetings", params, withAuth = true)
        parseListOrItems(body)
    }

    suspend fun getAssignmentsForCurrentTerm(
        studentId: Long,
        withoutMarks: Boolean? = null,
        onlyHomeWorks: Boolean? = null
    ): Result<List<AssignmentItem>> = runCatching {
        val params = buildMap {
            put("studentId", studentId.toString())
            if (withoutMarks != null) put("withoutMarks", withoutMarks.toString())
            if (onlyHomeWorks != null) put("onlyHomeWorks", onlyHomeWorks.toString())
        }
        val body = executeGet("${regionalBase()}/assignments/for-current-term", params, withAuth = true)
        parseListOrItems(body)
    }

    suspend fun getAssignmentDetail(assignmentId: Long, studentId: Long): Result<AssignmentDetail> = runCatching {
        val body = executeGet(
            "${regionalBase()}/assignments/$assignmentId",
            mapOf("studentId" to studentId.toString()),
            withAuth = true
        )
        json.decodeFromString(body)
    }

    suspend fun submitAnswerText(assignmentId: Long, studentId: Long, text: String): Result<Unit> = runCatching {
        val escaped = json.encodeToString(kotlinx.serialization.serializer<String>(), text)
        executePostJson(
            "${regionalBase()}/assignments/$assignmentId/answer/text",
            """{"text":$escaped}""",
            params = mapOf("studentId" to studentId.toString()),
            withAuth = true
        )
        Unit
    }

    suspend fun uploadAnswerFile(
        assignmentId: Long,
        studentId: Long,
        uri: android.net.Uri,
        fileName: String,
        mimeType: String?
    ): Result<Unit> = runCatching {
        val bytes = withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IOException("Не удалось прочитать файл")
        }
        val httpUrl = "${regionalBase()}/assignments/$assignmentId/answer/files".toHttpUrl().newBuilder()
            .addQueryParameter("studentId", studentId.toString())
            .addQueryParameter("lng", NetSchoolConfig.DEFAULT_LOCALE)
            .addQueryParameter("appVersion", NetSchoolConfig.APP_VERSION)
            .build()
        val mediaType = (mimeType ?: "application/octet-stream").toMediaTypeOrNull()
        val multipart = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", fileName, bytes.toRequestBody(mediaType))
            .addFormDataPart("description", fileName.take(255))
            .build()
        withContext(Dispatchers.IO) {
            val token = authStore.current().accessToken
            val req = Request.Builder()
                .url(httpUrl)
                .apply { if (token.isNotBlank()) header("Authorization", "Bearer $token") }
                .post(multipart)
                .build()
            http.newCall(req).execute().use { resp ->
                val respBody = resp.body?.string() ?: ""
                if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}: ${respBody.take(200)}")
            }
        }
    }

    suspend fun getTotals(studentId: Long, schoolYearId: Long? = null): Result<List<TotalItem>> = runCatching {
        val params = buildMap {
            put("studentId", studentId.toString())
            if (schoolYearId != null) put("schoolYearId", schoolYearId.toString())
        }
        val body = executeGet("${regionalBase()}/totals", params, withAuth = true)
        parseListOrItems(body)
    }

    suspend fun getSubjectPerformance(
        studentId: Long,
        subjectId: Long,
        termId: Long? = null
    ): Result<SubjectPerformanceResponse> = runCatching {
        val params = buildMap {
            put("studentId", studentId.toString())
            put("subjectId", subjectId.toString())
            if (termId != null && termId != 0L) put("termId", termId.toString())
        }
        val body = executeGet("${regionalBase()}/analytics/subject-performance", params, withAuth = true)
        json.decodeFromString(body)
    }

    suspend fun getMailMessages(userId: Long, boxType: String = "INBOX", page: Int = 1): Result<List<MailMessage>> = runCatching {
        val params = listOf(
            "userId" to userId.toString(),
            "boxType" to boxType,
            "page" to page.toString(),
            "pageSize" to "27",
            "expand" to "text",
            "expand" to "subject",
            "expand" to "author",
            "OrderInfo.Field" to "Sent",
            "OrderInfo.Ascending" to "false"
        )
        val body = executeGetList("${regionalBase()}/mail/messages", params, withAuth = true)
        parseListOrItems(body)
    }

    suspend fun getUnreadMailCount(userId: Long): Result<Int> = runCatching {
        val body = executeGet("${regionalBase()}/mail/messages/unread-count", mapOf("userId" to userId.toString()), withAuth = true)
        body.trim().toIntOrNull() ?: 0
    }

    suspend fun markMailRead(messageId: Long, userId: Long): Result<Unit> = runCatching {
        executePostJson("${regionalBase()}/mail/messages/$messageId/read", "{}", mapOf("userId" to userId.toString()), withAuth = true)
        Unit
    }

    suspend fun getAnnouncements(studentId: Long): Result<List<AnnouncementItem>> = runCatching {
        val body = executeGet("${regionalBase()}/announcements", mapOf("studentId" to studentId.toString()), withAuth = true)
        parseListOrItems(body)
    }

    suspend fun getPortfolios(): Result<List<PortfolioItem>> = runCatching {
        val body = executeGet("${regionalBase()}/portfolios", emptyMap(), withAuth = true)
        parseListOrItems(body)
    }

    suspend fun getReferenceTypes(studentId: Long): Result<List<ReferenceType>> = runCatching {
        val body = executeGet("${regionalBase()}/parent-references/ref-types", mapOf("studentId" to studentId.toString()), withAuth = true)
        parseListOrItems(body)
    }

    // --- Class Homework Sync (Cloudflare Worker + D1) ---

    suspend fun getClassHomework(serverUrl: String, classKey: String): Result<Map<String, SharedHomeworkItem>> = runCatching {
        val base = serverUrl.trim().trimEnd('/')
        check(base.isNotBlank() && classKey.isNotBlank())
        val httpUrl = "$base/homework".toHttpUrl().newBuilder()
            .addQueryParameter("classKey", classKey)
            .build()
        val body = withContext(Dispatchers.IO) {
            val req = Request.Builder().url(httpUrl).get().build()
            try {
                http.newCall(req).execute().use { resp ->
                    val respBody = resp.body?.string() ?: ""
                    if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}")
                    runCatching { cacheFileFor(httpUrl.toString()).writeText(respBody) }
                    respBody
                }
            } catch (e: IOException) {
                val disk = cacheFileFor(httpUrl.toString())
                if (disk.exists()) disk.readText() else throw e
            }
        }
        json.decodeFromString<SharedHomeworkResponse>(body).items.associateBy { it.hwKey }
    }

    suspend fun putClassHomework(
        serverUrl: String,
        classKey: String,
        hwKey: String,
        text: String,
        authorName: String
    ): Result<Unit> = runCatching {
        val base = serverUrl.trim().trimEnd('/')
        check(base.isNotBlank() && classKey.isNotBlank())
        val payload = json.encodeToString(
            mapOf(
                "classKey" to classKey,
                "hwKey" to hwKey,
                "text" to text,
                "authorName" to authorName
            )
        )
        withContext(Dispatchers.IO) {
            val body = payload.toRequestBody("application/json; charset=utf-8".toMediaType())
            val req = Request.Builder().url("$base/homework").put(body).build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}")
            }
        }
    }

    // --- OTA Updates ---

    suspend fun checkOtaUpdate(serverUrl: String): Result<OtaReleaseInfo> = runCatching {
        val base = serverUrl.trim().trimEnd('/')
        check(base.isNotBlank())
        val body = withContext(Dispatchers.IO) {
            val req = Request.Builder().url("$base/ota/latest").get().build()
            http.newCall(req).execute().use { resp ->
                val respBody = resp.body?.string() ?: ""
                if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}")
                respBody
            }
        }
        json.decodeFromString(body)
    }

    suspend fun downloadOtaApk(
        serverUrl: String,
        destFile: File,
        onProgress: (Float) -> Unit
    ): Result<File> = runCatching {
        val base = serverUrl.trim().trimEnd('/')
        check(base.isNotBlank())
        withContext(Dispatchers.IO) {
            val req = Request.Builder().url("$base/ota/apk").get().build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}")
                val body = resp.body ?: throw IOException("Empty response")
                val total = body.contentLength()
                var downloaded = 0L
                body.byteStream().use { input ->
                    destFile.outputStream().use { output ->
                        val buf = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buf)
                            if (read == -1) break
                            output.write(buf, 0, read)
                            downloaded += read
                            if (total > 0) {
                                onProgress((downloaded.toFloat() / total).coerceIn(0f, 1f))
                            }
                        }
                    }
                }
            }
        }
        destFile
    }

    // --- HTTP Helpers ---

    private inline fun <reified T> parseListOrItems(body: String): List<T> {
        val elem = json.parseToJsonElement(body)
        return when (elem) {
            is JsonArray -> elem.map { json.decodeFromJsonElement<T>(it) }
            is JsonObject -> {
                val arr = elem["items"] ?: elem["data"] ?: elem["classmeetings"] ?: elem["assignments"] ?: elem["messages"]
                if (arr is JsonArray) arr.map { json.decodeFromJsonElement<T>(it) } else emptyList()
            }
            else -> emptyList()
        }
    }

    private suspend fun executeGet(
        url: String,
        params: Map<String, String> = emptyMap(),
        withAuth: Boolean,
        retryOn401: Boolean = true
    ): String = executeGetList(url, params.entries.map { it.key to it.value }, withAuth, retryOn401)

    private suspend fun executeGetList(
        url: String,
        params: List<Pair<String, String>>,
        withAuth: Boolean,
        retryOn401: Boolean = true
    ): String = withContext(Dispatchers.IO) {
        val httpUrl = url.toHttpUrl().newBuilder().apply {
            params.forEach { (k, v) -> addQueryParameter(k, v) }
            addQueryParameter("lng", NetSchoolConfig.DEFAULT_LOCALE)
            addQueryParameter("appVersion", NetSchoolConfig.APP_VERSION)
        }.build()

        val cacheKey = httpUrl.toString()
        val cached = getCache[cacheKey]
        if (cached != null && System.currentTimeMillis() - cached.timestampMs < cacheTtlMs) {
            return@withContext cached.body
        }

        val reqBuilder = Request.Builder().url(httpUrl).get()
        if (withAuth) {
            val token = authStore.current().accessToken
            if (token.isNotBlank()) reqBuilder.header("Authorization", "Bearer $token")
        }

        return@withContext try {
            http.newCall(reqBuilder.build()).execute().use { resp ->
                if (resp.code == 401 && withAuth && retryOn401 && refreshToken()) {
                    return@withContext executeGetList(url, params, withAuth = true, retryOn401 = false)
                }
                val respBody = resp.body?.string() ?: ""
                if (!resp.isSuccessful) {
                    AppLogger.log(context, "API", "GET ${httpUrl.encodedPath} -> HTTP ${resp.code}")
                    throw IOException("HTTP ${resp.code}: ${respBody.take(300)}")
                }
                AppLogger.log(context, "API", "GET ${httpUrl.encodedPath} -> 200 (${respBody.length}b)")
                getCache[cacheKey] = CacheEntry(respBody, System.currentTimeMillis())
                runCatching { cacheFileFor(cacheKey).writeText(respBody) }
                respBody
            }
        } catch (e: IOException) {
            AppLogger.log(context, "API", "GET ${httpUrl.encodedPath} err=${e.message}")
            val diskFile = cacheFileFor(cacheKey)
            if (diskFile.exists()) {
                val offlineBody = diskFile.readText()
                getCache[cacheKey] = CacheEntry(offlineBody, System.currentTimeMillis())
                offlineBody
            } else {
                throw e
            }
        }
    }

    private suspend fun executePostForm(
        url: String,
        form: FormBody,
        withAuth: Boolean
    ): String = withContext(Dispatchers.IO) {
        val httpUrl = url.toHttpUrl().newBuilder()
            .addQueryParameter("lng", NetSchoolConfig.DEFAULT_LOCALE)
            .addQueryParameter("appVersion", NetSchoolConfig.APP_VERSION)
            .build()

        val reqBuilder = Request.Builder().url(httpUrl).post(form)
        if (withAuth) {
            val token = authStore.current().accessToken
            if (token.isNotBlank()) reqBuilder.header("Authorization", "Bearer $token")
        }
        http.newCall(reqBuilder.build()).execute().use { resp ->
            val respBody = resp.body?.string() ?: ""
            if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}: ${respBody.take(300)}")
            respBody
        }
    }

    private suspend fun executePostJson(
        url: String,
        jsonBody: String,
        params: Map<String, String> = emptyMap(),
        withAuth: Boolean,
        retryOn401: Boolean = true
    ): String = withContext(Dispatchers.IO) {
        val httpUrl = url.toHttpUrl().newBuilder().apply {
            params.forEach { (k, v) -> addQueryParameter(k, v) }
            addQueryParameter("lng", NetSchoolConfig.DEFAULT_LOCALE)
            addQueryParameter("appVersion", NetSchoolConfig.APP_VERSION)
        }.build()

        val body = jsonBody.toRequestBody("application/json; charset=utf-8".toMediaType())
        val reqBuilder = Request.Builder().url(httpUrl).post(body)
        if (withAuth) {
            val token = authStore.current().accessToken
            if (token.isNotBlank()) reqBuilder.header("Authorization", "Bearer $token")
        }

        http.newCall(reqBuilder.build()).execute().use { resp ->
            if (resp.code == 401 && withAuth && retryOn401 && refreshToken()) {
                return@withContext executePostJson(url, jsonBody, params, withAuth = true, retryOn401 = false)
            }
            val respBody = resp.body?.string() ?: ""
            if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}: ${respBody.take(300)}")
            respBody
        }
    }
}
