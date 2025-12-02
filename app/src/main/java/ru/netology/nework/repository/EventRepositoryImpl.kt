package ru.netology.nework.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.netology.nework.api.ApiService
import ru.netology.nework.auth.AppAuth
import ru.netology.nework.dao.EventDao
import ru.netology.nework.dto.Event
import ru.netology.nework.mapper.toDto
import ru.netology.nework.mapper.toEntity
import ru.netology.nework.util.processEmptyResponse
import javax.inject.Inject

class EventRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val eventDao: EventDao,
    private val appAuth: AppAuth,
) : BaseRepository(), EventRepository {

    override val data: Flow<List<Event>> = eventDao.getAll().map { it.toDto() }

    override fun dataById(id: Long): Flow<Event> = eventDao.getById(id).map { it.toDto() }

    override suspend fun getAll() = fetchAndCacheAll(
        apiCall = { apiService.getAllEvents() },
        daoInsert = { eventDao.insert(it) },
        mapper = { it.toEntity() }
    )

    override suspend fun save(event: Event): Event = fetchAndCacheSingle(
        apiCall = {
            apiService.saveEvent(
                event.copy(
                    authorId = appAuth.authState.value.id,
                    author = appAuth.authState.value.name ?: "",
                    published = java.time.Instant.now().toString(),
                )
            )
        },
        daoInsert = { eventDao.insert(it) },
        mapper = { it.toEntity() }
    )

    override suspend fun getById(id: Long): Event = fetchAndCacheSingle(
        apiCall = { apiService.getEventById(id) },
        daoInsert = { eventDao.insert(it) },
        mapper = { it.toEntity() }
    )

    override suspend fun removeById(id: Long) {
        processEmptyResponse { apiService.removeEventById(id) }
        eventDao.removeById(id)
    }

    override suspend fun likeById(id: Long): Event = fetchAndCacheSingle(
        apiCall = { apiService.likeEventById(id) },
        daoInsert = { eventDao.insert(it) },
        mapper = { it.toEntity() }
    )

    override suspend fun unlikeById(id: Long): Event = fetchAndCacheSingle(
        apiCall = { apiService.unlikeEventById(id) },
        daoInsert = { eventDao.insert(it) },
        mapper = { it.toEntity() }
    )

    override suspend fun participate(id: Long): Event = fetchAndCacheSingle(
        apiCall = { apiService.participateInEvent(id) },
        daoInsert = { eventDao.insert(it) },
        mapper = { it.toEntity() }
    )

    override suspend fun unparticipate(id: Long): Event = fetchAndCacheSingle(
        apiCall = { apiService.unParticipateInEvent(id) },
        daoInsert = { eventDao.insert(it) },
        mapper = { it.toEntity() }
    )
}
