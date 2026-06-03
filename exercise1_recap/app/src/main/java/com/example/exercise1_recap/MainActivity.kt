package com.example.exercise1_recap

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.AsyncTask
import android.os.Bundle
import android.os.IBinder
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.exercise1_recap.databinding.ActivityMainBinding
import com.example.exercise1_recap.service.CounterBackgroundService
import com.example.exercise1_recap.service.CounterBoundService
import com.example.exercise1_recap.service.CounterForegroundService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var boundService: CounterBoundService? = null
    private var monitorJob: Job? = null
    private var bound = false

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            boundService = (service as? CounterBoundService.LocalBinder)?.getService()
            bound = true
            startBoundServiceMonitoring()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            bound = false
            boundService = null
            monitorJob?.cancel()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackgroundTask.setOnClickListener {
            Intent(this, CounterBackgroundService::class.java).also(::startService)
            BackgroundDemoTask { result ->
                binding.tvAsyncTask.text = result
            }.execute(5)
        }

        binding.btnForegroundService.setOnClickListener {
            Intent(this, CounterForegroundService::class.java).also(::startForegroundService)
        }

        binding.btnBindService.setOnClickListener {
            Intent(this, CounterBoundService::class.java).also {
                startService(it)
                bindService(it, serviceConnection, Context.BIND_AUTO_CREATE)
            }
        }
    }

    private fun startBoundServiceMonitoring() {
        monitorJob?.cancel()
        monitorJob = lifecycleScope.launch {
            while (bound) {
                val current = boundService?.getCurrentCount() ?: 0
                binding.tvBoundStatus.text = getString(R.string.bound_counter_value, current)
                delay(1000)
            }
        }
    }

    override fun onDestroy() {
        if (bound) {
            unbindService(serviceConnection)
        }
        monitorJob?.cancel()
        super.onDestroy()
    }

    private class BackgroundDemoTask(
        private val onCompleted: (String) -> Unit
    ) : AsyncTask<Int, Int, String>() {

        override fun doInBackground(vararg params: Int?): String {
            val loops = params.firstOrNull() ?: 5
            repeat(loops) { index ->
                Thread.sleep(500)
                publishProgress(index + 1)
            }
            return "AsyncTask finished $loops synchronous loops"
        }

        override fun onPostExecute(result: String) {
            onCompleted(result)
        }
    }
}
