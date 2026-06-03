package com.example.exercise3_fitness.data

class FitnessRepository(private val dao: StepDao) {
    suspend fun addSteps(steps: Int) {
        dao.insert(StepEntity(steps = steps, createdAt = System.currentTimeMillis()))
    }

    suspend fun getTotalSteps(): Int = dao.totalSteps()
}
