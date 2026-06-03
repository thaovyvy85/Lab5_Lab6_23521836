package com.example.exercise1_recap.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

class CounterBoundService : Service() {

    private val binder = LocalBinder()
    private val serviceJob = Job()
    private val scope = CoroutineScope(Dispatchers.Default + serviceJob)
    private val counter = AtomicInteger(0)

    override fun onCreate() {
        super.onCreate()
        scope.launch {
            while (true) {
                delay(1_000)
                counter.incrementAndGet()
            }
        }
    }

    override fun onDestroy() {
        serviceJob.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder = binder

    fun getCurrentCount(): Int = counter.get()

    inner class LocalBinder : Binder() {
        fun getService(): CounterBoundService = this@CounterBoundService
    }
}
