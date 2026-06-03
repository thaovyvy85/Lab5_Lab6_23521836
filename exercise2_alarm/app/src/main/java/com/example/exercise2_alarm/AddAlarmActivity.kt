package com.example.exercise2_alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.exercise2_alarm.data.AlarmItem
import com.example.exercise2_alarm.data.AlarmRepository
import com.example.exercise2_alarm.data.DayOfWeekToken
import com.example.exercise2_alarm.databinding.ActivityAddAlarmBinding
import com.example.exercise2_alarm.receiver.AlarmReceiver
import java.time.LocalDateTime
import java.time.ZoneId

class AddAlarmActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddAlarmBinding
    private val hours = (1..12).map { it.toString() }
    private val minutes = (0..59).map { String.format("%02d", it) }
    private val meridiem = listOf("AM", "PM")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddAlarmBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.hourPicker.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, hours)
        binding.minutePicker.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, minutes)
        binding.meridiemPicker.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, meridiem)

        binding.etLabel.setText("A New Alarm!")

        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_save -> {
                    saveAlarm()
                    true
                }
                R.id.action_delete -> {
                    finish()
                    true
                }
                else -> false
            }
        }
        binding.toolbar.inflateMenu(R.menu.menu_add_alarm)
    }

    private fun saveAlarm() {
        val hour = binding.hourPicker.selectedItem.toString().toInt()
        val minute = binding.minutePicker.selectedItem.toString().toInt()
        val isPm = binding.meridiemPicker.selectedItem.toString() == "PM"
        val days = linkedSetOf<DayOfWeekToken>().apply {
            if (binding.cbMon.isChecked) add(DayOfWeekToken.MON)
            if (binding.cbTue.isChecked) add(DayOfWeekToken.TUE)
            if (binding.cbWed.isChecked) add(DayOfWeekToken.WED)
            if (binding.cbThu.isChecked) add(DayOfWeekToken.THU)
            if (binding.cbFri.isChecked) add(DayOfWeekToken.FRI)
            if (binding.cbSat.isChecked) add(DayOfWeekToken.SAT)
            if (binding.cbSun.isChecked) add(DayOfWeekToken.SUN)
        }
        val item = AlarmItem(
            id = System.currentTimeMillis().toInt(),
            hour = hour,
            minute = minute,
            isPm = isPm,
            label = binding.etLabel.text.toString().ifBlank { "A New Alarm!" },
            enabledDays = days
        )
        AlarmRepository.addOrReplace(item)
        scheduleAlarm(item)
        finish()
    }

    private fun scheduleAlarm(item: AlarmItem) {
        val hour24 = when {
            item.isPm && item.hour != 12 -> item.hour + 12
            !item.isPm && item.hour == 12 -> 0
            else -> item.hour
        }
        var triggerTime = LocalDateTime.now()
            .withHour(hour24)
            .withMinute(item.minute)
            .withSecond(0)
            .withNano(0)
        if (triggerTime.isBefore(LocalDateTime.now())) {
            triggerTime = triggerTime.plusDays(1)
        }

        val intent = Intent(this, AlarmReceiver::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_LABEL, item.label)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            item.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
            pendingIntent
        )
    }
}
