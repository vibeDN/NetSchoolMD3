package ru.netschool.md3.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class EndpointsResponse(
    val index: Int = 0,
    val pageSize: Int = 1000,
    val totalPages: Int = 1,
    val totalItems: Int = 0,
    val items: List<RegionEndpoint> = emptyList()
)

@Serializable
data class RegionEndpoint(
    val id: Int = 0,
    val serverId: String = "",
    val locationId: Int = 0,
    val name: String = "",
    val description: String? = null,
    val url: String = "",
    val timeout: Int = 30,
    val demo: Boolean = false,
    val modulePortfolio: Boolean = false,
    val moduleEvents: Boolean = false,
    val moduleReferences: Boolean = false,
    val moduleSchoolFood: Boolean = false,
    val modulePeriodEvents: Boolean = false,
    val pushNotifications: Boolean = false,
    val nationalCA: Boolean = false,
    val unavailable: Boolean = false,
    val comment: String? = null
)

@Serializable
data class TokenResponse(
    @SerialName("access_token") val accessToken: String = "",
    @SerialName("refresh_token") val refreshToken: String = "",
    @SerialName("expires_in") val expiresIn: Long = 3600,
    @SerialName("token_type") val tokenType: String = "Bearer"
)

@Serializable
data class UserEndpointItem(
    val serverId: String = "",
    val url: String? = null,
    val name: String? = null
)

@Serializable
data class UsersResponse(
    val students: List<StudentInfo> = emptyList(),
    val userId: Long? = null,
    val fullName: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val middleName: String? = null
)

@Serializable
data class StudentInfo(
    val id: Long = 0,
    val studentId: Long? = null,
    val userId: Long? = null,
    val fullName: String? = null,
    val name: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val middleName: String? = null,
    val className: String? = null,
    val schoolName: String? = null,
    val organizationName: String? = null,
    val schoolId: Long? = null
) {
    val effectiveId: Long get() = studentId ?: id
    val displayName: String
        get() = fullName ?: name ?: listOfNotNull(lastName, firstName, middleName)
            .joinToString(" ")
            .ifBlank { "Ученик #$effectiveId" }
}

@Serializable
data class SchoolYearInfo(
    val id: Long = 0,
    val name: String? = null,
    val startDate: String? = null,
    val endDate: String? = null
)

@Serializable
data class EducationInfo(
    val schoolYearId: Long? = null,
    val schoolYearName: String? = null,
    val schoolyear: SchoolYearInfo? = null,
    val isAddSchool: Boolean = false,
    val schoolName: String? = null,
    val className: String? = null,
    val isCurrent: Boolean? = null
) {
    val effectiveSchoolYearId: Long? get() = schoolyear?.id ?: schoolYearId
}

@Serializable
data class TermInfo(
    val id: Long = 0,
    val termId: Long? = null,
    val name: String = "",
    val startDate: String? = null,
    val endDate: String? = null,
    val isCurrent: Boolean = false
) {
    val effectiveId: Long get() = if (id != 0L) id else termId ?: 0L
}

@Serializable
data class SubjectInfo(
    val id: Long = 0,
    val subjectId: Long? = null,
    val name: String = "",
    val shortName: String? = null
) {
    val effectiveId: Long get() = if (id != 0L) id else subjectId ?: 0L
}

@Serializable
data class ClassMeeting(
    val id: Long = 0,
    val classmeetingId: Long? = null,
    val subjectId: Long? = null,
    val subjectName: String? = null,
    val lessonSubjectName: String? = null,
    val lessonNumber: Int? = null,
    val orderInDay: Int? = null,
    val scheduleTimeNumber: Int? = null,
    val order: Int? = null,
    val startTime: String? = null,
    val endTime: String? = null,
    val date: String? = null,
    val day: String? = null,
    val room: String? = null,
    val roomName: String? = null,
    val teacherName: String? = null,
    val teachers: List<MailAuthor> = emptyList(),
    val topic: String? = null,
    val lessonTheme: String? = null,
    val comment: String? = null,
    val isExtraActivity: Boolean = false,
    val isNoLessonSlot: Boolean = false,
    val distanceMeetingId: String? = null,
    val assignments: List<AssignmentItem> = emptyList(),
    val marks: List<MarkItem> = emptyList()
) {
    val effectiveId: Long get() = if (id != 0L) id else classmeetingId ?: 0L
    val title: String get() = subjectName ?: lessonSubjectName ?: "Урок"
    val effectiveLessonNumber: Int?
        get() = orderInDay ?: scheduleTimeNumber?.takeIf { it > 0 } ?: order?.takeIf { it > 0 } ?: lessonNumber
    val effectiveDate: String? get() = date?.take(10) ?: day?.take(10) ?: startTime?.take(10)
    val effectiveRoom: String? get() = room?.takeIf { it.isNotBlank() } ?: roomName?.takeIf { it.isNotBlank() }
    val effectiveTopic: String? get() = topic?.takeIf { it.isNotBlank() } ?: lessonTheme?.takeIf { it.isNotBlank() }
    val effectiveTeacher: String? get() = teacherName?.takeIf { it.isNotBlank() } ?: teachers.firstOrNull()?.name
    val startTimeFormatted: String? get() = formatIsoTime(startTime)
    val endTimeFormatted: String? get() = formatIsoTime(endTime)
}

private fun formatIsoTime(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    val tIdx = raw.indexOf('T')
    return if (tIdx != -1 && raw.length >= tIdx + 6) {
        raw.substring(tIdx + 1, tIdx + 6)
    } else {
        raw.take(5)
    }
}

@Serializable
data class MarkItem(
    val id: Long? = null,
    val mark: String? = null,
    val value: String? = null,
    val weight: Double? = null,
    val comment: String? = null,
    val assignmentType: String? = null,
    val dutyMark: Boolean = false
) {
    val displayMark: String get() = mark ?: value ?: ""
}

@Serializable
data class AssignmentItem(
    val id: Long = 0,
    val assignmentId: Long? = null,
    val assignmentName: String? = null,
    val name: String? = null,
    val subjectName: String? = null,
    val subjectId: Long? = null,
    val typeName: String? = null,
    val assignmentTypeName: String? = null,
    val dueDate: String? = null,
    val assignmentDate: String? = null,
    val date: String? = null,
    val mark: String? = null,
    val result: JsonElement? = null,
    val weight: Double? = null,
    val isCompleted: Boolean = false,
    val hasAnswer: Boolean = false,
    val duty: Boolean = false,
    val description: String? = null,
    val text: String? = null,
    val classmeetingId: Long? = null
) {
    val effectiveId: Long get() = if (id != 0L) id else assignmentId ?: 0L
    val title: String get() = assignmentName ?: name ?: "Задание"
    val effectiveMark: String?
        get() = mark?.takeIf { it.isNotBlank() }
            ?: result?.toString()?.trim('"')?.takeIf { it.isNotBlank() && it != "0" && it != "null" }
}

@Serializable
data class AssignmentDetail(
    val id: Long = 0,
    val assignmentName: String? = null,
    val subjectName: String? = null,
    val typeName: String? = null,
    val dueDate: String? = null,
    val description: String? = null,
    val text: String? = null,
    val mark: String? = null,
    val weight: Double? = null,
    val teacherName: String? = null,
    val attachments: List<AttachmentItem> = emptyList()
)

@Serializable
data class AttachmentItem(
    val id: Long = 0,
    val name: String? = null,
    val fileName: String? = null,
    val size: Long? = null
) {
    val displayName: String get() = name ?: fileName ?: "Файл #$id"
}

@Serializable
data class TotalItem(
    val subjectId: Long = 0,
    val subjectName: String = "",
    val averageMark: Double? = null,
    val classAverageMark: Double? = null,
    val termMarks: List<TermMark> = emptyList(),
    val termTotals: List<TermMark> = emptyList(),
    val examMark: String? = null,
    val yearMark: String? = null,
    val finalMark: String? = null
) {
    val effectiveTermMarks: List<TermMark> get() = termTotals.ifEmpty { termMarks }
}

@Serializable
data class TermMark(
    val termId: Long = 0,
    val termName: String? = null,
    val mark: String? = null,
    val averageMark: Double? = null
)

@Serializable
data class MailAuthor(
    val id: Long = 0,
    val name: String? = null
)

@Serializable
data class MailMessage(
    val id: Long = 0,
    val subject: String? = null,
    val text: String? = null,
    val body: String? = null,
    val preview: String? = null,
    val author: MailAuthor? = null,
    val authorName: String? = null,
    val authorId: Long? = null,
    val sent: String? = null,
    val sentDate: String? = null,
    val date: String? = null,
    val read: Boolean? = null,
    val isRead: Boolean = true,
    val hasAttachments: Boolean = false,
    val recipients: List<String> = emptyList()
) {
    val effectiveAuthor: String get() = author?.name ?: authorName ?: "Отправитель"
    val effectiveSubject: String get() = subject?.takeIf { it.isNotBlank() } ?: "(Без темы)"
    val effectiveBody: String get() = android.text.Html.fromHtml(
        text ?: body ?: preview ?: "",
        android.text.Html.FROM_HTML_MODE_LEGACY
    ).toString().trim()
    val effectiveDate: String? get() = sent ?: sentDate ?: date
    val effectiveIsRead: Boolean get() = read ?: isRead
}

@Serializable
data class MailMessagesResponse(
    val items: List<MailMessage> = emptyList(),
    val totalCount: Int = 0
)

@Serializable
data class AnnouncementItem(
    val id: Long = 0,
    val title: String? = null,
    val name: String? = null,
    val text: String? = null,
    val description: String? = null,
    val postDate: String? = null,
    val date: String? = null,
    val authorName: String? = null,
    val isRead: Boolean = true,
    val attachments: List<AttachmentItem> = emptyList()
)

@Serializable
data class PortfolioItem(
    val id: Long = 0,
    val title: String? = null,
    val name: String? = null,
    val category: String? = null,
    val date: String? = null,
    val description: String? = null
)

@Serializable
data class ReferenceType(
    val id: Long = 0,
    val name: String = "",
    val description: String? = null
)

@Serializable
data class RawApiData(
    val json: JsonElement
)

@Serializable
data class SubjectPerformanceResponse(
    val averageMark: Double? = null,
    val classAverageMark: Double? = null,
    val marks: List<PerformanceMarkItem> = emptyList(),
    val results: List<PerformanceMarkItem> = emptyList(),
    val assignments: List<AssignmentItem> = emptyList()
)

@Serializable
data class PerformanceMarkItem(
    val mark: String? = null,
    val value: String? = null,
    val result: JsonElement? = null,
    val weight: Double? = null,
    val date: String? = null,
    val assignmentDate: String? = null,
    val assignmentName: String? = null,
    val assignmentTypeName: String? = null
) {
    val displayMark: String?
        get() = mark?.takeIf { it.isNotBlank() }
            ?: value?.takeIf { it.isNotBlank() }
            ?: result?.toString()?.trim('"')?.takeIf { it.isNotBlank() && it != "0" && it != "null" }
}

@Serializable
data class SharedHomeworkItem(
    val hwKey: String = "",
    val text: String = "",
    val authorName: String = "",
    val updatedAt: Long = 0L
)

@Serializable
data class SharedHomeworkResponse(
    val items: List<SharedHomeworkItem> = emptyList()
)

@Serializable
data class OtaReleaseInfo(
    val versionCode: Long = 0,
    val versionName: String = "",
    val changelog: String = "",
    val sizeBytes: Long = 0
)
