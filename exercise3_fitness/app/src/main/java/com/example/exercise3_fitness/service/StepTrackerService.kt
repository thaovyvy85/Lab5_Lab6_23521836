package com.example.exercise3_fitness.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.exercise3_fitness.R
import com.example.exercise3_fitness.data.FitnessDatabase
import com.example.exercise3_fitness.data.FitnessRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class StepTrackerService : Service() {

    private val binder = LocalBinder()
    private val serviceJob = Job()
    private val scope = CoroutineScope(Dispatchers.IO + serviceJob)
    private lateinit var repository: FitnessRepository
    private var totalSteps = 0
    private val quotes = listOf(
        "Quest accepted: every step counts.",
        "Momentum beats motivation.",
        "XP grows with movement."
    )

    override fun onCreate() {
        super.onCreate()
        repository = FitnessRepository(FitnessDatabase.get(this).stepDao())
        createChannel()
        startForeground(301, notificationFor("Steps: 0 | Quest accepted"))
        scope.launch {
            totalSteps = repository.getTotalSteps()
            var quoteIndex = 0
            while (true) {
                val delta = Random.nextInt(25, 90)
                repository.addSteps(delta)
                totalSteps += delta
                val manager = getSystemService(NotificationManager::class.java)
                manager.notify(301, notificationFor("Steps: $totalSteps | ${quotes[quoteIndex]}"))
                quoteIndex = (quoteIndex + 1) % quotes.size
                delay(4_000)
            }
        }
    }

    private fun notificationFor(text: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_quest)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(text)
            .setOngoing(true)
            .build()

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Fitness Quest", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    fun getTotalSteps(): Int = totalSteps

    override fun onDestroy() {
        serviceJob.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder = binder

    inner class LocalBinder : Binder() {
        fun getService(): StepTrackerService = this@StepTrackerService
    }

    companion object {
        private const val CHANNEL_ID = "fitness_quest_channel"
    }
}
