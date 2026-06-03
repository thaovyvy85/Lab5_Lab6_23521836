package com.example.exercise3_fitness

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.exercise3_fitness.databinding.ActivityMainBinding
import com.example.exercise3_fitness.network.GeminiService
import com.example.exercise3_fitness.service.FitnessStats
import com.example.exercise3_fitness.service.StatsAsyncTask
import com.example.exercise3_fitness.service.StepTrackerService
import com.example.exercise3_fitness.wear.WearSyncManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var trackerService: StepTrackerService? = null
    private var monitoringJob: Job? = null
    private var isBound = false
    private val geminiService = GeminiService()
    private lateinit var wearSyncManager: WearSyncManager
    private val goal = 10_000

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            trackerService = (service as? StepTrackerService.LocalBinder)?.getService()
            isBound = true
            beginMonitoring()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            trackerService = null
            isBound = false
            monitoringJob?.cancel()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        wearSyncManager = WearSyncManager(this)

        Intent(this, StepTrackerService::class.java).also {
            startForegroundService(it)
            bindService(it, connection, Context.BIND_AUTO_CREATE)
        }
    }

    private fun beginMonitoring() {
        monitoringJob?.cancel()
        monitoringJob = lifecycleScope.launch {
            while (trackerService != null) {
                val steps = trackerService?.getTotalSteps() ?: 0
                StatsAsyncTask(::renderStats).execute(steps)
                delay(3_000)
            }
        }
    }

    private fun renderStats(stats: FitnessStats) {
        binding.tvSteps.text = getString(R.string.steps_value, stats.steps)
        binding.tvCalories.text = getString(R.string.calories_value, stats.calories)
        binding.tvPoints.text = getString(R.string.points_value, stats.points)
        binding.progressQuest.max = goal
        binding.progressQuest.progress = min(stats.steps, goal)
        binding.tvGoal.text = getString(R.string.goal_value, stats.steps, goal)

        val unlocked = mutableListOf<String>()
        val badges = listOf(
            1000 to binding.badgeBronze,
            5000 to binding.badgeSilver,
            10000 to binding.badgeGold
        )
        badges.forEach { (threshold, view) ->
            if (stats.steps >= threshold) {
                view.alpha = 1f
                view.startAnimation(AnimationUtils.loadAnimation(this, R.anim.badge_pop))
                unlocked += view.text.toString()
            } else {
                view.alpha = 0.4f
            }
        }
        wearSyncManager.pushFitnessState(stats.steps, unlocked)

        lifecycleScope.launch {
            val insight = geminiService.fetchInsight(
                apiKey = "",
                steps = stats.steps,
                calories = stats.calories,
                points = stats.points
            )
            binding.tvRecommendation.text = insight.recommendation
            binding.tvEncouragement.text = insight.encouragement
        }
    }

    override fun onDestroy() {
        monitoringJob?.cancel()
        if (isBound) {
            unbindService(connection)
        }
        super.onDestroy()
    }
}
