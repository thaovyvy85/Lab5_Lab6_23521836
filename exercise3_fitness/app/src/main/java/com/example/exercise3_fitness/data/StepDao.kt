package com.example.exercise3_fitness.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface StepDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(step: StepEntity)

    @Query("SELECT COALESCE(SUM(steps), 0) FROM steps")
    suspend fun totalSteps(): Int
}
