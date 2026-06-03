package com.example.exercise3_fitness.service

import android.os.AsyncTask

data class FitnessStats(
    val steps: Int,
    val calories: Double,
    val points: Int
)

class StatsAsyncTask(
    private val onFinished: (FitnessStats) -> Unit
) : AsyncTask<Int, Unit, FitnessStats>() {

    override fun doInBackground(vararg params: Int?): FitnessStats {
        val steps = params.firstOrNull() ?: 0
        val calories = steps * 0.04
        val points = steps / 100
        return FitnessStats(steps, calories, points)
    }

    override fun onPostExecute(result: FitnessStats) {
        onFinished(result)
    }
}
