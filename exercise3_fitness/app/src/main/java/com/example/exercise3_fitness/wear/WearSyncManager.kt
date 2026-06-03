package com.example.exercise3_fitness.wear

import android.content.Context
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable

class WearSyncManager(private val context: Context) {
    fun pushFitnessState(steps: Int, unlockedBadges: List<String>) {
        val request = PutDataMapRequest.create(PATH).apply {
            dataMap.putInt("steps", steps)
            dataMap.putStringArrayList("badges", ArrayList(unlockedBadges))
            dataMap.putLong("updated_at", System.currentTimeMillis())
        }.asPutDataRequest().setUrgent()
        Wearable.getDataClient(context).putDataItem(request)
    }

    companion object {
        const val PATH = "/fitness_quest_state"
    }
}
