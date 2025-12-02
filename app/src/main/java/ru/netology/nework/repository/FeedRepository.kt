package ru.netology.nework.repository

import kotlinx.coroutines.flow.Flow

interface FeedRepository<T> {
    val data: Flow<List<T>>
    suspend fun getAll()
    suspend fun save(item: T): T
    suspend fun removeById(id: Long)
    suspend fun likeById(id: Long): T
    suspend fun unlikeById(id: Long): T
}
