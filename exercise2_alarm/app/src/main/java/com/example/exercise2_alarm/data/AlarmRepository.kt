package com.example.exercise2_alarm.data

object AlarmRepository {
    private val alarms = mutableListOf(
        AlarmItem(
            id = 1,
            hour = 7,
            minute = 30,
            isPm = false,
            label = "Morning Stretch",
            enabledDays = DayOfWeekToken.entries.toSet()
        )
    )

    fun all(): List<AlarmItem> = alarms.toList()

    fun addOrReplace(alarm: AlarmItem) {
        alarms.removeAll { it.id == alarm.id }
        alarms.add(0, alarm)
    }

    fun delete(id: Int) {
        alarms.removeAll { it.id == id }
    }
}
