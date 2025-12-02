package ru.netology.nework.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.netology.nework.api.ApiService
import ru.netology.nework.auth.AppAuth
import ru.netology.nework.dao.JobDao
import ru.netology.nework.dto.Job
import ru.netology.nework.mapper.toDto
import ru.netology.nework.mapper.toEntity
import ru.netology.nework.util.processEmptyResponse
import ru.netology.nework.util.processResponse
import javax.inject.Inject

class JobRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val jobDao: JobDao,
    private val appAuth: AppAuth,
) : JobRepository {
    override fun getJobs(userId: Long): Flow<List<Job>> = jobDao.getAllByOwnerId(userId).map { it.toDto() }

    override suspend fun loadJobs(userId: Long) {
        val body = processResponse { apiService.getJobs(userId) }
        jobDao.insert(body.toEntity(userId))
    }

    override suspend fun saveJob(job: Job): Job {
        val body = processResponse { apiService.saveJob(job) }
        val ownerId = appAuth.authState.value.id
        jobDao.insert(body.toEntity(ownerId))
        return body
    }

    override suspend fun removeJobById(id: Long) {
        processEmptyResponse { apiService.removeJobById(id) }
        jobDao.removeById(id)
    }
}
