package ru.netschool.md3.data.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Calendar

@Serializable
data class BellSlot(
    val number: Int,
    val start: String,
    val end: String
)

@Serializable
data class CustomLessonSlot(
    val number: Int,
    val subject: String,
    val room: String = ""
)

@Serializable
data class CustomScheduleConfig(
    val name: String = "Своё расписание",
    val bells: List<BellSlot> = defaultBells(),
    val saturdayBells: List<BellSlot> = defaultSaturdayBells(),
    // Keys: "1" = Monday .. "6" = Saturday (Calendar.MONDAY=2 .. Calendar.SATURDAY=7 mapped to 1..6)
    val days: Map<String, List<CustomLessonSlot>> = defaultDays()
) {
    fun lessonsForCalendarDay(dayOfWeek: Int): List<CustomLessonSlot> {
        val key = when (dayOfWeek) {
            Calendar.MONDAY -> "1"
            Calendar.TUESDAY -> "2"
            Calendar.WEDNESDAY -> "3"
            Calendar.THURSDAY -> "4"
            Calendar.FRIDAY -> "5"
            Calendar.SATURDAY -> "6"
            else -> return emptyList()
        }
        return days[key].orEmpty().sortedBy { it.number }
    }

    fun bellFor(number: Int, dayOfWeek: Int = Calendar.MONDAY): BellSlot? {
        val list = if (dayOfWeek == Calendar.SATURDAY) saturdayBells else bells
        return list.firstOrNull { it.number == number } ?: bells.firstOrNull { it.number == number }
    }

    fun toPrettyJson(): String = prettyJson.encodeToString(this)

    companion object {
        private val prettyJson = Json {
            prettyPrint = true
            ignoreUnknownKeys = true
        }

        fun fromJson(raw: String): Result<CustomScheduleConfig> = runCatching {
            prettyJson.decodeFromString<CustomScheduleConfig>(raw)
        }

        fun defaultBells(): List<BellSlot> = listOf(
            BellSlot(1, "08:00", "08:40"),
            BellSlot(2, "08:45", "09:25"),
            BellSlot(3, "09:40", "10:20"),
            BellSlot(4, "10:35", "11:15"),
            BellSlot(5, "11:30", "12:10"),
            BellSlot(6, "12:25", "13:05"),
            BellSlot(7, "13:20", "14:00")
        )

        fun defaultSaturdayBells(): List<BellSlot> = listOf(
            BellSlot(1, "08:00", "08:40"),
            BellSlot(2, "08:50", "09:30"),
            BellSlot(3, "09:40", "10:20"),
            BellSlot(4, "10:30", "11:10"),
            BellSlot(5, "11:20", "12:00"),
            BellSlot(6, "12:10", "12:50"),
            BellSlot(7, "13:00", "13:40")
        )

        fun defaultDays(): Map<String, List<CustomLessonSlot>> = emptyMap()
    }
}
