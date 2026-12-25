package ru.netschool.md3.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object ScheduleMerger {

    private val apiFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun mergeForDay(
        config: CustomScheduleConfig,
        dayCal: Calendar,
        apiLessons: List<ClassMeeting>,
        assignments: List<AssignmentItem>
    ): List<ClassMeeting> {
        val dateStr = apiFmt.format(dayCal.time)
        val dayApiLessons = apiLessons
            .filter { !it.isNoLessonSlot && (it.effectiveDate == null || it.effectiveDate == dateStr) }
            .map { cm ->
                if (cm.assignments.isNotEmpty()) cm
                else cm.copy(assignments = assignments.filter { it.classmeetingId == cm.effectiveId })
            }

        val dayOfWeek = dayCal.get(Calendar.DAY_OF_WEEK)
        val customSlots = config.lessonsForCalendarDay(dayOfWeek)
        if (customSlots.isEmpty()) {
            return dayApiLessons.sortedWith(
                compareBy({ it.effectiveLessonNumber ?: Int.MAX_VALUE }, { it.startTime ?: "" })
            )
        }

        val usedApiIds = mutableSetOf<Long>()
        val merged = customSlots.map { slot ->
            val match = findBestMatch(slot, dayApiLessons, usedApiIds)
            if (match != null) usedApiIds.add(match.effectiveId)
            val bell = config.bellFor(slot.number, dayOfWeek)
            ClassMeeting(
                id = match?.effectiveId ?: (slot.number.toLong() * -1),
                subjectId = match?.subjectId,
                subjectName = slot.subject,
                orderInDay = slot.number,
                startTime = bell?.start ?: match?.startTimeFormatted,
                endTime = bell?.end ?: match?.endTimeFormatted,
                date = dateStr,
                room = slot.room.ifBlank { match?.effectiveRoom },
                teacherName = match?.effectiveTeacher,
                teachers = match?.teachers ?: emptyList(),
                topic = match?.effectiveTopic,
                marks = match?.marks ?: emptyList(),
                assignments = match?.assignments ?: emptyList()
            )
        }

        val extra = dayApiLessons.filter { it.isExtraActivity && it.effectiveId !in usedApiIds }
        return (merged + extra).sortedWith(
            compareBy({ it.effectiveLessonNumber ?: Int.MAX_VALUE }, { it.startTime ?: "" })
        )
    }

    private fun findBestMatch(
        slot: CustomLessonSlot,
        apiLessons: List<ClassMeeting>,
        usedIds: Set<Long>
    ): ClassMeeting? {
        val candidates = apiLessons.filter { it.effectiveId !in usedIds && subjectsMatch(slot.subject, it.title) }
        if (candidates.isEmpty()) return null
        return candidates.minByOrNull { kotlin.math.abs((it.effectiveLessonNumber ?: slot.number) - slot.number) }
    }

    private fun subjectsMatch(custom: String, api: String): Boolean {
        val a = custom.lowercase().trim()
        val b = api.lowercase().trim()
        if (a == b || b.contains(a) || a.contains(b)) return true
        if (a.startsWith("изо") && b.contains("изобраз")) return true
        if (a.contains("нем") && (b.contains("нем") || b.contains("франц") || b.contains("второй иностр"))) return true
        if (a.contains("физ") && !a.contains("физик") && b.contains("физ")) return true
        if (a.contains("труд") && (b.contains("труд") || b.contains("технолог"))) return true
        if (a.contains("вероят") && b.contains("вероят")) return true
        return false
    }
}
