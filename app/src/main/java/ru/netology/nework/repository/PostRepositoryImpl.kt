package ru.netology.nework.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.MultipartBody
import ru.netology.nework.api.ApiService
import ru.netology.nework.auth.AppAuth
import ru.netology.nework.dao.PostDao
import ru.netology.nework.dto.Media
import ru.netology.nework.dto.Post
import ru.netology.nework.mapper.toDto
import ru.netology.nework.mapper.toEntity
import ru.netology.nework.util.processEmptyResponse
import ru.netology.nework.util.processResponse
import javax.inject.Inject

class PostRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val postDao: PostDao,
    private val appAuth: AppAuth,
) : BaseRepository(), PostRepository {

    override val data: Flow<List<Post>> = postDao.getAll().map { it.toDto() }

    override fun dataById(id: Long): Flow<Post> = postDao.getById(id).map { it.toDto() }

    override suspend fun getAll() = fetchAndCacheAll(
        apiCall = { apiService.getAllPosts() },
        daoInsert = { postDao.insert(it) },
        mapper = { it.toEntity() }
    )

    override suspend fun save(post: Post): Post = fetchAndCacheSingle(
        apiCall = {
            apiService.savePost(
                post.copy(
                    authorId = appAuth.authState.value.id,
                    author = appAuth.authState.value.name ?: "",
                    published = java.time.Instant.now().toString(),
                )
            )
        },
        daoInsert = { postDao.insert(it) },
        mapper = { it.toEntity() }
    )

    override suspend fun getById(id: Long): Post = fetchAndCacheSingle(
        apiCall = { apiService.getPostById(id) },
        daoInsert = { postDao.insert(it) },
        mapper = { it.toEntity() }
    )

    override suspend fun saveMedia(media: MultipartBody.Part): Media {
        return processResponse { apiService.saveMedia(media) }
    }

    override suspend fun removeById(id: Long) {
        processEmptyResponse { apiService.removePostById(id) }
        postDao.removeById(id)
    }

    override suspend fun getWall(userId: Long): List<Post> {
        return processResponse { apiService.getWall(userId) }
    }

    override suspend fun likeById(id: Long): Post = fetchAndCacheSingle(
        apiCall = { apiService.likePostById(id) },
        daoInsert = { postDao.insert(it) },
        mapper = { it.toEntity() }
    )

    override suspend fun unlikeById(id: Long): Post = fetchAndCacheSingle(
        apiCall = { apiService.unlikePostById(id) },
        daoInsert = { postDao.insert(it) },
        mapper = { it.toEntity() }
    )
}