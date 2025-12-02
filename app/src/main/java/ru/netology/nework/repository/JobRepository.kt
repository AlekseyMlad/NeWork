package ru.netology.nework.repository

import kotlinx.coroutines.flow.Flow
import ru.netology.nework.dto.Job

interface JobRepository {
    fun getJobs(userId: Long): Flow<List<Job>>
    suspend fun loadJobs(userId: Long)
    suspend fun saveJob(job: Job): Job
    suspend fun removeJobById(id: Long)
}
