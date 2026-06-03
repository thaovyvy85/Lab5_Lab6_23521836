package com.example.exercise2_alarm.data

import java.time.LocalTime

data class AlarmItem(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val isPm: Boolean,
    val label: String,
    val enabledDays: Set<DayOfWeekToken>
) {
    fun formattedTime(): String {
        val localTime = LocalTime.of(
            if (isPm) (hour % 12) + 12 else hour % 12,
            minute
        )
        val displayHour = if (hour == 0) 12 else hour
        val suffix = if (isPm) "PM" else "AM"
        return String.format("%d:%02d %s", displayHour, localTime.minute, suffix)
    }

    fun daysLabel(): String = DayOfWeekToken.entries.joinToString(" ") {
        if (enabledDays.contains(it)) it.short else "•"
    }
}

enum class DayOfWeekToken(val short: String) {
    MON("M"),
    TUE("Tu"),
    WED("W"),
    THU("Th"),
    FRI("F"),
    SAT("Sa"),
    SUN("Su")
}
