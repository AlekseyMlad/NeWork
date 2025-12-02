package ru.netology.nework.repository

import kotlinx.coroutines.flow.Flow
import ru.netology.nework.dto.Event

interface EventRepository : FeedRepository<Event> {
    fun dataById(id: Long): Flow<Event>
    suspend fun getById(id: Long): Event
    suspend fun participate(id: Long): Event
    suspend fun unparticipate(id: Long): Event
}
