package ru.netology.nework.repository

import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody
import ru.netology.nework.dto.Media
import ru.netology.nework.dto.Post

interface PostRepository : FeedRepository<Post> {
    fun dataById(id: Long): Flow<Post>
    suspend fun getById(id: Long): Post
    suspend fun saveMedia(media: MultipartBody.Part): Media
    suspend fun getWall(userId: Long): List<Post>
}
