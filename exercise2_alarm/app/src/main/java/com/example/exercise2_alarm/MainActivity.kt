package com.example.exercise2_alarm

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.exercise2_alarm.data.AlarmRepository
import com.example.exercise2_alarm.databinding.ActivityAlarmMainBinding
import com.example.exercise2_alarm.ui.AlarmAdapter

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAlarmMainBinding
    private val adapter = AlarmAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAlarmMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        binding.recyclerAlarms.layoutManager = LinearLayoutManager(this)
        binding.recyclerAlarms.adapter = adapter

        binding.fabAddAlarm.setOnClickListener {
            startActivity(Intent(this, AddAlarmActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.submitList(AlarmRepository.all())
    }
}
